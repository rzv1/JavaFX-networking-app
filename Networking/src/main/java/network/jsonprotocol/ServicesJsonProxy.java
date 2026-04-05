package network.jsonprotocol;

import com.google.gson.Gson;
import model.Participant;
import model.ParticipantDTO;
import model.RaceDTO;
import model.User;
import network.DTOUtils;
import network.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import services.AppException;
import services.IObserver;
import services.IServices;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;

public class ServicesJsonProxy implements IServices {
    private String host;
    private int port;
    private IObserver client;
    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private Socket connection;
    private BlockingDeque<Response> gresponses;
    private volatile boolean finished;
    private static Logger logger = LogManager.getLogger(ServicesJsonProxy.class);

    public ServicesJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;
        gresponses = new LinkedBlockingDeque<Response>();
    }

    private class ReaderThread implements Runnable {
        public void run() {
            while (!finished) {
                try {
                    String responseLine = input.readLine();
                    logger.debug("response received {}", responseLine);
                    Response response = gsonFormatter.fromJson(responseLine, Response.class);
                    if (isUpdate(response)){
                        handleUpdate();
                    } else {
                        try {
                            gresponses.put(response);
                        } catch (InterruptedException e) {
                            logger.error(e);
                        }
                    }
                } catch (IOException e) {
                    logger.error(e);
                }
            }
        }
    }

    private void handleUpdate() {
        client.update();
    }

    private boolean isUpdate(Response response) {
        return response.getType() == ResponseType.UPDATE_DATA;
    }

    private void startReader() {
        Thread tw = new Thread(new ReaderThread());
        tw.start();
    }

    private void initializeConnection() throws AppException {
        try {
            gsonFormatter = new Gson();
            connection = new Socket(host, port);
            output = new PrintWriter(connection.getOutputStream());
            output.flush();
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            finished = false;
            startReader();
        } catch (IOException e) {
            logger.error(e);
        }
    }

    private void sendRequest(Request request) {
        String reqLine = gsonFormatter.toJson(request);
        try {
            output.println(reqLine);
            output.flush();
        } catch (Exception e) {
            throw new AppException("Error sending object" + e);
        }
    }

    private Response readResponse() {
        Response response = null;
        try {
            response = gresponses.take();
        } catch (InterruptedException e) {
            logger.error(e);
        }
        return response;
    }

    private void closeConnection() {
        finished = true;
        try {
            input.close();
            output.close();
            connection.close();
            client = null;
        } catch (IOException e) {
            logger.error(e);
        }
    }

    public void login(User user,IObserver client) throws AppException {
        initializeConnection();
        user.setPassword(TextUtils.simpleEncode(user.getPassword()));
        Request req = JsonProtocolUtils.createLoginRequest(user);
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.OK) {
            this.client = client;
            return;
        }
        if (response.getType() == ResponseType.ERROR) {
            closeConnection();
            throw new AppException(response.getErrorMessage());
        }
    }

    @Override
    public void logout(User user, IObserver client) throws AppException {
        user.setPassword("");
        Request req = JsonProtocolUtils.createLogoutRequest(user);
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.OK) {
            this.client = null;
            closeConnection();
        } else {
            throw new AppException(response.getErrorMessage());
        }
    }

    public List<ParticipantDTO> getAllParticipants() {
        Request req = JsonProtocolUtils.createGetParticipantsRequest();
        sendRequest(req);
        Response response = readResponse();
        return response.getParticipants();
    }

    public List<RaceDTO> getAllRaces() {
        Request req = JsonProtocolUtils.createGetRacesRequest();
        sendRequest(req);
        Response response = readResponse();
        return response.getRaces();
    }

    public List<ParticipantDTO> getAllParticipantsById(List<Long> ids) {
        Request req = JsonProtocolUtils.createGetParticipantsByIdRequest(new RaceDTO(0L, "", "", ids, 0));
        sendRequest(req);
        Response response = readResponse();
        return response.getParticipants();
    }

    public List<RaceDTO> getAllRacesById(List<Long> ids) {
        Request req = JsonProtocolUtils.createGetRacesByIdRequest(new ParticipantDTO(0L, "", 0, ids, 0));
        sendRequest(req);
        Response response = readResponse();
        return response.getRaces();
    }

    @Override
    public Participant saveParticipant(String name, Integer age, List<Long> races) {
        ParticipantDTO part = new ParticipantDTO(0L, name, age, races, races.size());
        Request req = JsonProtocolUtils.createSaveParticipantRequest(part);
        sendRequest(req);
        Response response = readResponse();
        Participant p = DTOUtils.getFromDTO(response.getParticipant());
        return p;
    }

    @Override
    public void updateParticipant(Long id, List<Long> longs) {
        ParticipantDTO part = new ParticipantDTO(id, "", 0, longs, 0);
        Request req = JsonProtocolUtils.createUpdateParticipantRequest(part);
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            throw new AppException(response.getErrorMessage());
        }
    }
}

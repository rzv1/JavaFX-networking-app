package network.jsonprotocol;

import com.google.gson.Gson;

import model.Participant;
import model.ParticipantDTO;
import model.RaceDTO;
import model.User;
import network.jsonprotocol.utils.JsonProtocolUtils;
import network.jsonprotocol.utils.Request;
import network.jsonprotocol.utils.Response;
import network.jsonprotocol.utils.ResponseType;
import network.utils.DTOUtils;
import network.utils.TextUtils;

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

import java.util.List;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * Proxy class that implements the IServices interface and provides the client 
 * with thread-safe access to the services over TCP connection with the server.
 * Each request is sent as a JSON object and the response is received as a JSON object.
 * Requests and responses are sent line by line.
 */
public class ServerProxy implements IServices {
    // Server configuration
    private String host;
    private int port;

    // Client interface reference
    private IObserver client;

    // Input and output streams for communication with the server
    // BufferedReader was chosen because it has a method that blocks until a line is read
    private BufferedReader input;
    // PrintWriter for sending requests to the server
    // It is used to send requests to the server line by line
    // and it has a method that flushes the buffer which is necessary for
    // ensuring that the request is sent to the server
    private PrintWriter output;

    // Gson formatter for serializing and deserializing objects
    // It is better than XML because it is more concise and it is easier to parse
    private Gson gsonFormatter;
    
    // TCP socket for communication with the server
    // This field will be set to a new Socket object each time the login method
    // is called 
    // and will be set to null when the logout method is called
    private Socket connection;

    // Queue for storing responses from the server
    // Normally, BlockingQueue is used for thread safety, but LinkedBlockingDeque
    // is used here because it extends BlockingQueue and implements Deque
    // and has FIFO semantics (First-In, First-Out)
    private BlockingDeque<Response> gresponses;

    // Volatile is used to ensure visibility of the variable across threads
    // when it's set to true in one thread and read in another
    // Otherwise, the other thread might cache the value of finished and never see
    // the updated value
    private volatile boolean finished;

    private static Logger logger = LogManager.getLogger(ServerProxy.class);

    public ServerProxy(String host, int port) {
        this.host = host;
        this.port = port;
        gresponses = new LinkedBlockingDeque<Response>();
    }

    /**
     * Thread that reads responses from the server
     */
    private class ReaderThread implements Runnable {
        public void run() {
            while (!finished) {
                try {
                    String responseLine = input.readLine();
                    if (responseLine == null) {
                        logger.debug("Server connection closed");
                        break;
                    }
                    logger.debug("response received {}", responseLine);
                    Response response = gsonFormatter.fromJson(responseLine, Response.class);

                    if (isUpdate(response)) {
                        handleUpdate(response);
                    } else {
                        try {
                            gresponses.put(response);
                        } catch (InterruptedException e) {
                            logger.error(e);
                        }
                    }
                } catch (IOException e) {
                    if (!finished) {
                        logger.error(e);
                    }
                }
            }
        }
    }

    /**
     * Starts the reader thread
     * 
     */
    private void startReader() {
        Thread tw = new Thread(new ReaderThread());
        tw.start();
    }

    /**
     * Initializes the connection to the server
     * 
     * @throws AppException
     */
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
            throw new AppException(e.getMessage());
        }
    }

    /**    (non-Javadoc)
     * Starter method for creating a Socket (persistent) connection to the server for the logged client
     * 
     * @see services.IServices#login(model.User, services.IObserver)
     */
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

    /**
     * Handles the update event
     */
    private void handleUpdate(Response response) {
        if (client != null) {
            if (response != null && response.getParticipant() != null) {
                client.update(response.getParticipant());
            } else {
                client.update();
            }
        }
    }

    private boolean isUpdate(Response response) {
        return response != null && response.getType() == ResponseType.UPDATE_DATA;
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
    }
}

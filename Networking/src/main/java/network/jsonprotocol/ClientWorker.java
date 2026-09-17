package network.jsonprotocol;

import model.User;
import model.Participant;
import model.ParticipantDTO;

import com.google.gson.Gson;

import network.jsonprotocol.utils.JsonProtocolUtils;
import network.jsonprotocol.utils.Request;
import network.jsonprotocol.utils.RequestType;
import network.jsonprotocol.utils.Response;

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

/**
 * Thread that handles requests from a single client and sends responses to it.
 */
public class ClientWorker implements Runnable, IObserver {
    // Services container
    private final IServices services;
    // Client connection
    private final Socket connection;

    private BufferedReader input;
    private PrintWriter output;
    
    // Gson formatter
    private final Gson gsonFormatter;
    // Volatile boolean to indicate if the client is connected
    private volatile boolean connected;
    private volatile String currentUsername;
    
    private static final Logger logger = LogManager.getLogger(ClientWorker.class);

    public ClientWorker(IServices services, Socket connection) {
        this.services = services;
        this.connection = connection;
        gsonFormatter = new Gson();
        try {
            output = new PrintWriter(connection.getOutputStream());
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            connected = true;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }

    public void run() {
        while (connected) {
            try {
                String requestLine = input.readLine();
                if (requestLine == null) {
                    connected = false;
                    break;
                }
                Request request = gsonFormatter.fromJson(requestLine, Request.class);
                if (request != null) {
                    Response response = handleRequest(request);
                    if (response != null) {
                        sendResponse(response);
                    }
                }
            } catch (IOException e) {
                logger.error(e);
                connected = false;
            }
        }
        try {
            if (currentUsername != null) {
                try {
                    services.logout(new User(currentUsername, ""), this);
                } catch (Exception e) {
                    logger.debug("Automatic logout cleanup: {}", e.getMessage());
                }
                currentUsername = null;
            }
            if (input != null) input.close();
            if (output != null) output.close();
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (IOException e) {
            logger.error(e);
        }
    }

    private static final Response okResponse = JsonProtocolUtils.createOkResponse();

    private Response handleRequest(Request request) {
        if (request.getType() == RequestType.LOGIN) {
            logger.debug("Login request {}...", request.getUser());
            User user = DTOUtils.getFromDTO(request.getUser());
            user.setPassword(TextUtils.simpleDecode(user.getPassword()));
            try {
                services.login(user, this);
                this.currentUsername = user.getUsername();
                return okResponse;
            } catch (Exception e) {
                connected = false;
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
        if (request.getType() == RequestType.LOGOUT) {
            logger.debug("Logout request {}...", request.getUser());
            User user = DTOUtils.getFromDTO(request.getUser());
            try {
                services.logout(user, this);
                this.currentUsername = null;
                connected = false;
                return okResponse;
            } catch (Exception e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
        if (request.getType() == RequestType.GET_PARTICIPANTS) {
            logger.debug("Get participants request by {}...", request.getUser());
            return JsonProtocolUtils.createGetParticipantsResponse(services.getAllParticipants());
        }
        if (request.getType() == RequestType.GET_PARTICIPANTS_BY_ID) {
            logger.debug("Get participants by id request by {}...", request.getUser());
            return JsonProtocolUtils.createGetParticipantsByIdResponse(services.getAllParticipantsById(request.getRace().participantsId()));
        }
        if (request.getType() == RequestType.GET_RACES) {
            logger.debug("Get races request by {}...", request.getUser());
            return JsonProtocolUtils.createGetRacesResponse(services.getAllRaces());
        }
        if (request.getType() == RequestType.GET_RACES_BY_ID) {
            logger.debug("Get races by id request by {}...", request.getUser());
            return JsonProtocolUtils.createGetRacesByIdResponse(services.getAllRacesById(request.getParticipant().raceIds()));
        }
        if (request.getType() == RequestType.SAVE_PARTICIPANT) {
            logger.debug("Save participant request by {}...", request.getUser());
            ParticipantDTO participant = request.getParticipant();
            Participant p = services.saveParticipant(participant.name(), participant.age(), participant.raceIds());
            ParticipantDTO partDTO = DTOUtils.getDTO(p);
            return JsonProtocolUtils.createSaveParticipantResponse(partDTO);
        }
        if (request.getType() == RequestType.UPDATE_PARTICIPANT) {
            logger.debug("Update participant request by {}...", request.getUser());
            ParticipantDTO participant = request.getParticipant();
            services.updateParticipant(participant.id(), participant.raceIds());
            return JsonProtocolUtils.createUpdateParticipantResponse();
        }
        return null;
    }

    @Override
    public void update() {
        Response response = JsonProtocolUtils.createUpdateParticipantResponse();
        sendResponse(response);
    }

    @Override
    public void update(Object param) {
        Response response = JsonProtocolUtils.createUpdateParticipantResponse(param);
        sendResponse(response);
    }

    private void sendResponse(Response response) {
        String responseLine = gsonFormatter.toJson(response);
        logger.debug("sending response " + responseLine);
        synchronized (output) {
            output.println(responseLine);
            output.flush();
        }
    }

}

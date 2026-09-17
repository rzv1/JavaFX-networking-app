package network.jsonprotocol.utils;

import model.ParticipantDTO;
import model.RaceDTO;
import model.User;
import network.utils.DTOUtils;

import java.util.List;

public class JsonProtocolUtils {
    public static Response createOkResponse() {
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        return resp;
    }
    public static Response createErrorResponse(String errMessage) {
        Response resp = new Response();
        resp.setType(ResponseType.ERROR);
        resp.setErrorMessage(errMessage);
        return resp;
    }
    public static Response createGetParticipantsResponse(List<ParticipantDTO> parts) {
        Response resp = new Response();
        resp.setType(ResponseType.GET_PARTICIPANTS);
        resp.setParticipants(parts);
        return resp;
    }
    public static Response createGetParticipantsByIdResponse(List<ParticipantDTO> parts) {
        Response resp = new Response();
        resp.setType(ResponseType.GET_PARTICIPANTS_BY_ID);
        resp.setParticipants(parts);
        return resp;
    }
    public static Response createGetRacesResponse(List<RaceDTO> races) {
        Response resp = new Response();
        resp.setType(ResponseType.GET_RACES);
        resp.setRaces(races);
        return resp;
    }
    public static Response createGetRacesByIdResponse(List<RaceDTO> races) {
        Response resp = new Response();
        resp.setType(ResponseType.GET_RACES_BY_ID);
        resp.setRaces(races);
        return resp;
    }
    public static Response createSaveParticipantResponse(ParticipantDTO part) {
        Response resp = new Response();
        resp.setType(ResponseType.SAVE_PARTICIPANT);
        resp.setParticipant(part);
        return resp;
    }
    public static Response createUpdateParticipantResponse() {
        Response resp = new Response();
        resp.setType(ResponseType.UPDATE_DATA);
        return resp;
    }
    public static Response createUpdateParticipantResponse(Object param) {
        Response resp = new Response();
        resp.setType(ResponseType.UPDATE_DATA);
        if (param instanceof ParticipantDTO part) {
            resp.setParticipant(part);
        }
        return resp;
    }

    public static Request createLoginRequest(User user) {
        Request req = new Request();
        req.setType(RequestType.LOGIN);
        req.setUser(DTOUtils.getDTO(user));
        return req;
    }
    public static Request createLogoutRequest(User user) {
        Request req = new Request();
        req.setType(RequestType.LOGOUT);
        req.setUser(DTOUtils.getDTO(user));
        return req;
    }
    public static Request createGetParticipantsRequest() {
        Request req = new Request();
        req.setType(RequestType.GET_PARTICIPANTS);
        return req;
    }
    public static Request createGetParticipantsByIdRequest(RaceDTO race) {
        Request req = new Request();
        req.setType(RequestType.GET_PARTICIPANTS_BY_ID);
        req.setRace(race);
        return req;
    }
    public static Request createGetRacesRequest() {
        Request req = new Request();
        req.setType(RequestType.GET_RACES);
        return req;
    }
    public static Request createGetRacesByIdRequest(ParticipantDTO part) {
        Request req = new Request();
        req.setType(RequestType.GET_RACES_BY_ID);
        req.setParticipant(part);
        return req;
    }
    public static Request createSaveParticipantRequest(ParticipantDTO part) {
        Request req = new Request();
        req.setType(RequestType.SAVE_PARTICIPANT);
        req.setParticipant(part);
        return req;
    }
    public static Request createUpdateParticipantRequest(ParticipantDTO part) {
        Request req = new Request();
        req.setType(RequestType.UPDATE_PARTICIPANT);
        req.setParticipant(part);
        return req;
    }
}

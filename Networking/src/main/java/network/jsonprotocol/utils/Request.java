package network.jsonprotocol.utils;

import model.ParticipantDTO;
import model.RaceDTO;
import model.UserDTO;

public class Request {
    private RequestType type;
    private UserDTO user;
    private ParticipantDTO participant;
    private RaceDTO race;

    public Request(){}

    public RequestType getType() {
        return type;
    }

    public void setType(RequestType type) {
        this.type = type;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public ParticipantDTO getParticipant() {
        return participant;
    }

    public void setParticipant(ParticipantDTO participant) {
        this.participant = participant;
    }

    public RaceDTO getRace() {
        return race;
    }

    public void setRace(RaceDTO race) {
        this.race = race;
    }

    @Override
    public String toString() {
        return "Request{" +
                "type=" + type +
                ", user=" + user +
                ", participant=" + participant +
                ", race=" + race +
                '}';
    }
}

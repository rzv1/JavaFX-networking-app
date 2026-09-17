package network.utils;

import model.Participant;
import model.ParticipantDTO;
import model.User;
import model.UserDTO;

public class DTOUtils {
    public static User getFromDTO(UserDTO u){
        User usr = new User(u.username(), u.password());
        usr.setID(u.id());
        return usr;
    }
    public static Participant getFromDTO(ParticipantDTO p) {
        Participant part = new Participant(p.name(), p.age(), p.raceIds());
        part.setID(p.id());
        return part;
    }
    public static UserDTO getDTO(User u){
        return new UserDTO(u.getID(), u.getUsername(), u.getPassword());
    }
    public static ParticipantDTO getDTO(Participant p) {
        return new ParticipantDTO(p.getID(), p.getName(), p.getAge(), p.getRaces(), p.getRaces().size());
    }
}
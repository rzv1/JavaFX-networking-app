package services;

import model.Participant;
import model.ParticipantDTO;
import model.RaceDTO;
import model.User;

import java.util.List;

public interface IServices {
    void login(User user, IObserver client) throws AppException;
    void logout(User user, IObserver client) throws AppException;

    List<ParticipantDTO> getAllParticipants();

    List<ParticipantDTO> getAllParticipantsById(List<Long> longs);

    List<RaceDTO> getAllRaces();

    List<RaceDTO> getAllRacesById(List<Long> longs);

    Participant saveParticipant(String name, Integer age, List<Long> longs);

    void updateParticipant(Long id, List<Long> longs);
}

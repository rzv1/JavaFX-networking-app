package persistence;

import model.Participant;

import java.util.List;

public interface IParticipantRepo extends IRepo<Participant, Long> {
    Participant save(Participant p);
    List<Long> findAllRacesForParticipant(Long id);
    void saveRegistration(Long participantId, Long raceId);
    void deleteRegistration(Long participantId, Long raceId);
}

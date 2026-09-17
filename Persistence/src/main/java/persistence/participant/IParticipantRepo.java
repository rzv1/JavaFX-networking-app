package persistence.participant;

import model.Participant;

import persistence.base.IRepo;

import java.util.List;

public interface IParticipantRepo extends IRepo<Participant, Long> {
    Participant save(Participant p);
    List<Long> findAllRacesForParticipant(Long id);
    void saveRegistration(Long participantId, Long raceId);
    void deleteRegistration(Long participantId, Long raceId);
}

package persistence.race;

import persistence.base.IRepo;

import model.Race;

import java.util.List;

public interface IRaceRepository extends IRepo<Race, Long> {
    List<Long> findAllParticipantsForRace(Long id);
}
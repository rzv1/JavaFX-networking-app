package server.services;


import model.Race;
import model.RaceDTO;
import persistence.race.RaceRepository;

import java.util.ArrayList;
import java.util.List;

public class RaceService {
    private final RaceRepository repo;

    public RaceService(RaceRepository repo) {
        this.repo = repo;
    }

    public List<RaceDTO> getAllRaces() {
        List<RaceDTO> raceDTOs = new ArrayList<>();
        List<Race> races =  repo.findAll();
        races.forEach(r -> {
            raceDTOs.add(new RaceDTO(r.getID(), r.getDistance(), r.getStyle(), r.getParticipants(), r.getParticipants().size()));
        });
        return raceDTOs;
    }

    public List<RaceDTO> getAllRacesById(List<Long> ids){
        List<RaceDTO> raceDTOS = new ArrayList<>();
        ids.forEach(id -> {
            Race r = repo.findOne(id);
            raceDTOS.add(new RaceDTO(r.getID(), r.getDistance(), r.getStyle(), r.getParticipants(), r.getParticipants().size()));
        });
        return raceDTOS;
    }
}

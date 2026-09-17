package server.services;


import model.Participant;
import model.ParticipantDTO;
import persistence.participant.ParticipantRepo;

import java.util.ArrayList;
import java.util.List;

public class ParticipantService {
    private final ParticipantRepo repo;

    public ParticipantService(ParticipantRepo repo) {
        this.repo = repo;
    }

    public List<ParticipantDTO> getAllParticipants() {
        List<ParticipantDTO> participantDTOs = new ArrayList<>();
        List<Participant> participants = repo.findAll();
        participants.forEach(p -> {
            participantDTOs.add(new ParticipantDTO(p.getID(), p.getName(), p.getAge(), p.getRaces(), p.getRaces().size()));
        });
        return participantDTOs;
    }

    public List<ParticipantDTO> getAllParticipantsById(List<Long> ids){
        List<Participant> participants = new ArrayList<>();
        List<ParticipantDTO> participantDTOS = new ArrayList<>();
        ids.forEach(id -> participants.add(repo.findOne(id)));
        participants.forEach(p -> participantDTOS.add(new ParticipantDTO(p.getID(), p.getName(), p.getAge(), p.getRaces(), p.getRaces().size())));
        return participantDTOS;
    }

    public Participant saveParticipant(String name, Integer age, List<Long> races) {
        return repo.save(new Participant(name, age, races));
    }

    public void updateParticipant(Long id, List<Long> races) {
        List<Long> oldRaces = repo.findAllRacesForParticipant(id);
        oldRaces.forEach(r -> {
            repo.deleteRegistration(id, r);
        });
        races.forEach(r -> {
            repo.saveRegistration(id, r);
        });
    }
}

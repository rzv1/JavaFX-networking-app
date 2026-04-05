package model;

import java.util.List;

public record ParticipantDTO(Long id, String name, Integer age, List<Long> raceIds, Integer noRaces) {
}


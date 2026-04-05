package model;

import java.util.List;

public record RaceDTO(Long id, String distance, String style, List<Long> participantsId, Integer noParticipants) {
}

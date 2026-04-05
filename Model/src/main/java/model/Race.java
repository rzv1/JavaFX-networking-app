package model;

import java.util.List;

public class Race extends Entity<Long>{
    private final String distance;
    private final String style;
    private final List<Long> participants;

    public Race(String distance, String style, List<Long> participants) {
        this.distance = distance;
        this.style = style;
        this.participants = participants;
    }

    public String getDistance() {
        return distance;
    }

    public String getStyle() {
        return style;
    }

    public List<Long> getParticipants() {
        return participants;
    }
}

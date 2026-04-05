package model;

import java.util.List;

public class Participant extends Entity<Long> {
    private final String name;
    private final Integer age;
    private final List<Long> races;

    public Participant(String name, Integer age, List<Long> races) {
        this.name = name;
        this.age = age;
        this.races = races;
    }

    public String getName() {
        return name;
    }

    public Integer getAge() {
        return age;
    }

    public List<Long> getRaces() {
        return races;
    }
}

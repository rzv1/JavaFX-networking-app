package model;

public class Entity<T> {
    private T ID;

    public T getID() {
        return ID;
    }

    public void setID(T ID) {
        this.ID = ID;
    }
}

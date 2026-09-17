package services;

public interface IObserver {
    void update();
    default void update(Object param) {
        update();
    }
}


import java.util.ArrayList;
import java.util.List;

// Manages a list of GameObserver subscribers and fires events to all of them
public class EventManager {
    // List of observers subscribed to game events
    private List<GameObserver> observers;

    public EventManager() {
        observers = new ArrayList<>();
    }

    // Subscribe an observer to receive events
    public void subscribe(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // Unsubscribe an observer from receiving events
    public void unsubscribe(GameObserver observer) {
        observers.remove(observer);
    }

    // Notify all observers of an event
    public void notify(String event, String data) {
        for (GameObserver observer : observers) {
            observer.onEvent(event, data);
        }
    }
}

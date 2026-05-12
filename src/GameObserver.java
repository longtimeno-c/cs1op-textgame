// Observer interface for game events.
// Part of the Observer design pattern.
public interface GameObserver {

    /**
     * Called when a game event occurs.
     * @param event the type of event
     * @param data additional data about the event
     */
    void onEvent(String event, String data);
}

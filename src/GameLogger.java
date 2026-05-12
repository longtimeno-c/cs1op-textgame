// Implements GameObserver and logs game events to the console
public class GameLogger implements GameObserver {
    @Override
    public void onEvent(String event, String data) {
        // Handle specific event types differently if needed
        switch (event) {
            case "ROOM_ENTER":
                System.out.println("[LOG] Entered room: " + data);
                break;
            case "ITEM_PICKUP":
                System.out.println("[LOG] Picked up item: " + data);
                break;
            case "COMBAT":
                System.out.println("[LOG] Combat event: " + data);
                break;
            case "PLAYER_DAMAGE":
                System.out.println("[LOG] Player took damage: " + data);
                break;
            case "ENEMY_DEFEATED":
                System.out.println("[LOG] Enemy defeated: " + data);
                break;
            case "GAME_OVER":
                System.out.println("[LOG] Game over: " + data);
                break;
            default:
                System.out.println("[LOG] " + event + ": " + data);
        }
    }
}

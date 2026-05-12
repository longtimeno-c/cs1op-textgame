import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests for the Room class.
public class RoomTest {

    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room("Test Room", "A simple test room.");
    }

    @Test
    void testRoomName() {
        assertEquals("Test Room", room.getName());
    }

    @Test
    void testSetAndGetExit() {
        Room north = new Room("North Room", "Room to the north.");
        room.setExit("north", north);
        assertEquals(north, room.getExit("north"));
    }

    @Test
    void testGetExitReturnsNullForInvalidDirection() {
        assertNull(room.getExit("up"));
    }

    @Test
    void testMultipleExits() {
        Room north = new Room("North", "N");
        Room south = new Room("South", "S");
        room.setExit("north", north);
        room.setExit("south", south);
        assertEquals(2, room.getExits().size());
        assertEquals(north, room.getExit("north"));
        assertEquals(south, room.getExit("south"));
    }

    @Test
    void testAddItem() {
        Item item = new Item("key", "A brass key.");
        room.addItem(item);
        assertEquals(1, room.getItems().size());
        assertEquals("key", room.getItems().get(0).getName());
    }

    @Test
    void testRemoveItem() {
        Item item = new Item("sword", "A sword.");
        room.addItem(item);
        Item removed = room.removeItem("sword");
        assertNotNull(removed);
        assertEquals("sword", removed.getName());
        assertTrue(room.getItems().isEmpty());
    }

    @Test
    void testRemoveItemCaseInsensitive() {
        room.addItem(new Item("Potion", "A potion."));
        Item removed = room.removeItem("potion");
        assertNotNull(removed);
    }

    @Test
    void testRemoveItemNotPresent() {
        Item removed = room.removeItem("nonexistent");
        assertNull(removed);
    }

    @Test
    void testLockedState() {
        assertFalse(room.isLocked());
        room.setLocked(true);
        assertTrue(room.isLocked());
        room.setLocked(false);
        assertFalse(room.isLocked());
    }

    @Test
    void testSetAndGetEnemy() {
        assertNull(room.getEnemy());
        Enemy goblin = new Enemy("Goblin", 30, 5);
        room.setEnemy(goblin);
        assertNotNull(room.getEnemy());
        assertEquals("Goblin", room.getEnemy().getName());
    }

    @Test
    void testDescriptionIncludesItems() {
        room.addItem(new Item("torch", "A torch."));
        String desc = room.getDescription();
        assertTrue(desc.contains("torch"));
    }

    @Test
    void testDescriptionIncludesEnemy() {
        room.setEnemy(new Enemy("Skeleton", 50, 10));
        String desc = room.getDescription();
        assertTrue(desc.contains("Skeleton"));
    }

    @Test
    void testDescriptionIncludesExits() {
        room.setExit("north", new Room("N", "N"));
        String desc = room.getDescription();
        assertTrue(desc.contains("north"));
    }
}

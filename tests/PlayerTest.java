import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests for the Player class.
public class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player("TestPlayer");
    }

    @Test
    void testInitialHealth() {
        assertEquals(100, player.getHealth());
    }

    @Test
    void testInitialAttackPower() {
        assertEquals(10, player.getAttackPower());
    }

    @Test
    void testTakeDamage() {
        player.takeDamage(30);
        assertEquals(70, player.getHealth());
    }

    @Test
    void testTakeDamageDoesNotGoBelowZero() {
        player.takeDamage(200);
        assertEquals(0, player.getHealth());
    }

    @Test
    void testIsAlive() {
        assertTrue(player.isAlive());
        player.takeDamage(100);
        assertFalse(player.isAlive());
    }

    @Test
    void testSetHealth() {
        player.setHealth(50);
        assertEquals(50, player.getHealth());
    }

    @Test
    void testSetAttackPower() {
        player.setAttackPower(25);
        assertEquals(25, player.getAttackPower());
    }

    @Test
    void testAddAndGetItem() {
        Item sword = new Item("sword", "A rusty sword.");
        player.addItem(sword);
        assertNotNull(player.getItem("sword"));
        assertEquals("sword", player.getItem("sword").getName());
    }

    @Test
    void testGetItemCaseInsensitive() {
        Item sword = new Item("Sword", "A rusty sword.");
        player.addItem(sword);
        assertNotNull(player.getItem("sword"));
    }

    @Test
    void testRemoveItem() {
        Item potion = new Item("potion", "A healing potion.");
        player.addItem(potion);
        Item removed = player.removeItem("potion");
        assertNotNull(removed);
        assertNull(player.getItem("potion"));
    }

    @Test
    void testRemoveItemNotInInventory() {
        Item removed = player.removeItem("nonexistent");
        assertNull(removed);
    }

    @Test
    void testHasItem() {
        assertFalse(player.hasItem("sword"));
        player.addItem(new Item("sword", "A sword."));
        assertTrue(player.hasItem("sword"));
    }

    @Test
    void testInventoryStartsEmpty() {
        assertTrue(player.getInventory().isEmpty());
    }

    @Test
    void testSetCurrentRoom() {
        Room room = new Room("Test Room", "A test room.");
        player.setCurrentRoom(room);
        assertEquals(room, player.getCurrentRoom());
    }
}

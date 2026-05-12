import java.util.ArrayList;
import java.util.List;

// Represents the player character. Extends Character (inheritance).
public class Player extends Character {
    private Room currentRoom;
    private List<Item> inventory;
    private int attackPower;

    public Player(String name) {
        super(name, 100);
        this.inventory = new ArrayList<>();
        this.attackPower = 10;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    @Override
    public int getAttackPower() {
        return attackPower;
    }

    public void setAttackPower(int attackPower) {
        this.attackPower = attackPower;
    }

    public boolean hasItem(String itemName) {
        return getItem(itemName) != null;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(Room room) {
        this.currentRoom = room;
    }

    public void addItem(Item item) {
        inventory.add(item);
        System.out.println("Picked up: " + item.getName());
    }

    public Item getItem(String itemName) {
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }

    public Item removeItem(String itemName) {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).getName().equalsIgnoreCase(itemName)) {
                return inventory.remove(i);
            }
        }
        return null;
    }

    public List<Item> getInventory() {
        return inventory;
    }

    public void showInventory() {
        if (inventory.isEmpty()) {
            System.out.println("Your inventory is empty.");
        } else {
            System.out.println("Inventory:");
            for (Item item : inventory) {
                System.out.println("  - " + item.getName());
            }
        }
    }
}

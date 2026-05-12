import java.util.Scanner;

// Game engine class (Singleton pattern).
// Manages the main game loop and state.
public class Game {
    private static Game instance;
    private Player player;
    private boolean running;
    private Scanner scanner;
    private EventManager eventManager;

    private Game() {
        this.scanner = new Scanner(System.in);
        this.running = false;
        this.eventManager = new EventManager();
        this.eventManager.subscribe(new GameLogger());
    }

    // Returns the single Game instance (Singleton).
    public static Game getInstance() {
        if (instance == null) {
            instance = new Game();
        }
        return instance;
    }

    // Starts the game loop.
    public void start() {
        System.out.println("=== The Forgotten Dungeon ===");
        System.out.println("You awaken in a dark, cold room. You don't remember how you got here.");
        System.out.println("Find the amulet and escape through the dungeon exit to win.");
        System.out.println("Type 'help' for a list of commands.\n");

        player = new Player("Adventurer");
        setupRooms();
        running = true;

        while (running) {
            System.out.print("> ");
            String input = scanner.nextLine().trim().toLowerCase();
            handleCommand(input);
        }

        System.out.println("Thanks for playing!");
        scanner.close();
    }

    // Creates the rooms and connects them together.
    private void setupRooms() {
        // Create rooms
        Room cell = new Room("Dungeon Cell",
            "A cold, damp cell with stone walls. Faint light seeps through a crack in the ceiling.");
        Room corridor = new Room("Corridor",
            "A long, narrow corridor lit by flickering torches on the walls.");
        Room armoury = new Room("Armoury",
            "A small room lined with weapon racks. Most are empty, but a few items remain.");
        Room library = new Room("Library",
            "Dusty bookshelves tower from floor to ceiling. Cobwebs drape across the forgotten tomes.");
        Room greatHall = new Room("Great Hall",
            "A vast hall with crumbling stone pillars. A tattered banner hangs from the far wall.");
        Room crypt = new Room("Crypt",
            "Rows of stone sarcophagi line the walls. The air is thick with the smell of decay.");
        Room exit = new Room("Dungeon Exit",
            "A heavy iron door stands before you. Beyond it, you can see daylight.");

        // Connect rooms with exits
        cell.setExit("north", corridor);

        corridor.setExit("south", cell);
        corridor.setExit("north", greatHall);
        corridor.setExit("east", armoury);
        corridor.setExit("west", library);

        armoury.setExit("west", corridor);

        library.setExit("east", corridor);

        greatHall.setExit("south", corridor);
        greatHall.setExit("north", crypt);
        greatHall.setExit("east", exit);

        crypt.setExit("south", greatHall);

        exit.setExit("west", greatHall);

        // Place items in rooms
        cell.addItem(new Item("torch", "A wooden torch. It flickers with a faint flame."));
        armoury.addItem(new Item("sword", "A rusty but usable iron sword."));
        armoury.addItem(new Item("shield", "A battered wooden shield."));
        library.addItem(new Item("key", "A small brass key with strange markings."));
        library.addItem(new Item("scroll", "An ancient scroll with faded writing."));
        crypt.addItem(new Item("potion", "A glass vial filled with a glowing red liquid. Restores health."));
        greatHall.addItem(new Item("amulet", "A golden amulet that pulses with warmth."));

        // The exit door is locked — requires the key
        exit.setLocked(true);

        // Place enemies in rooms using the Factory pattern
        corridor.setEnemy(EnemyFactory.createEnemy("goblin"));
        greatHall.setEnemy(EnemyFactory.createEnemy("skeleton"));
        crypt.setEnemy(EnemyFactory.createEnemy("dragon"));

        // Place the player in the starting room
        player.setCurrentRoom(cell);
        System.out.println(player.getCurrentRoom().getDescription());
    }

    // Processes a player command.
    private void handleCommand(String input) {
        if (input.isEmpty()) return;

        // Handle commands with arguments
        if (input.startsWith("go ")) {
            String direction = input.substring(3).trim();
            handleGo(direction);
            return;
        }
        if (input.startsWith("take ")) {
            String itemName = input.substring(5).trim();
            handleTake(itemName);
            return;
        }
        if (input.startsWith("use ")) {
            String itemName = input.substring(4).trim();
            handleUse(itemName);
            return;
        }

        switch (input) {
            case "help":
                printHelp();
                break;
            case "look":
                System.out.println(player.getCurrentRoom().getDescription());
                break;
            case "inventory":
                player.showInventory();
                break;
            case "health":
                System.out.println("Health: " + player.getHealth() + "/100");
                break;
            case "attack":
                handleAttack();
                break;
            case "quit":
                running = false;
                break;
            default:
                System.out.println("Unknown command. Type 'help' for options.");
                break;
        }
    }

    // Handles the 'go <direction>' command for room navigation.
    private void handleGo(String direction) {
        Room currentRoom = player.getCurrentRoom();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("You can't go that way.");
        } else if (nextRoom.isLocked()) {
            System.out.println("The way is locked. You need to find a way to unlock it.");
        } else {
            // Block movement if a living enemy is in the current room
            Enemy currentEnemy = currentRoom.getEnemy();
            if (currentEnemy != null && currentEnemy.isAlive()) {
                System.out.println("The " + currentEnemy.getName() + " blocks your escape! You must defeat it first.");
                return;
            }

            player.setCurrentRoom(nextRoom);
            System.out.println("You move " + direction + ".");
            System.out.println(nextRoom.getDescription());
            eventManager.notify("ROOM_ENTER", nextRoom.getName());

            // Check win condition
            if (nextRoom.getName().equals("Dungeon Exit") && player.hasItem("amulet")) {
                System.out.println("\nYou step through the iron door into the sunlight, clutching the golden amulet.");
                System.out.println("You have escaped The Forgotten Dungeon!");
                System.out.println("=== YOU WIN ===");
                eventManager.notify("GAME_WIN", "Player escaped with the amulet");
                running = false;
                return;
            } else if (nextRoom.getName().equals("Dungeon Exit") && !player.hasItem("amulet")) {
                System.out.println("The door is open, but something holds you back... You feel you must find a worthy treasure first.");
            }

            // Enemy encounter
            Enemy enemy = nextRoom.getEnemy();
            if (enemy != null && enemy.isAlive()) {
                System.out.println("The " + enemy.getName() + " blocks your path! Type 'attack' to fight.");
            }
        }
    }

    // Handles the 'take <item>' command.
    private void handleTake(String itemName) {
        Room currentRoom = player.getCurrentRoom();
        Item item = currentRoom.removeItem(itemName);

        if (item == null) {
            System.out.println("There is no '" + itemName + "' here.");
        } else {
            player.addItem(item);
            eventManager.notify("ITEM_PICKUP", item.getName());
        }
    }

    // Handles the 'use <item>' command.
    private void handleUse(String itemName) {
        Item item = player.getItem(itemName);

        if (item == null) {
            System.out.println("You don't have '" + itemName + "' in your inventory.");
            return;
        }

        switch (itemName) {
            case "key":
                // Check if adjacent room is locked
                Room currentRoom = player.getCurrentRoom();
                boolean unlocked = false;
                for (Room adjacent : currentRoom.getExits().values()) {
                    if (adjacent.isLocked()) {
                        adjacent.setLocked(false);
                        unlocked = true;
                        System.out.println("You use the key. You hear a click — the way ahead is now unlocked!");
                        player.removeItem(itemName);
                        break;
                    }
                }
                if (!unlocked) {
                    System.out.println("There is nothing to unlock here.");
                }
                break;
            case "potion":
                int oldHealth = player.getHealth();
                player.setHealth(Math.min(100, player.getHealth() + 30));
                player.removeItem(itemName);
                System.out.println("You drink the potion. Health restored from " + oldHealth + " to " + player.getHealth() + ".");
                break;
            case "scroll":
                System.out.println("The scroll reads: 'The exit lies beyond the Great Hall. Only the key will open the way.'");
                break;
            case "sword":
                player.setAttackPower(25);
                System.out.println("You equip the sword. Your attack power increases to 25!");
                break;
            default:
                System.out.println("You can't use that here.");
                break;
        }
    }

    // Handles the 'attack' command for turn-based combat.
    private void handleAttack() {
        Room currentRoom = player.getCurrentRoom();
        Enemy enemy = currentRoom.getEnemy();

        if (enemy == null || !enemy.isAlive()) {
            System.out.println("There is nothing to attack here.");
            return;
        }

        // Player attacks enemy
        int playerDamage = player.getAttackPower();
        if (player.hasItem("sword")) {
            playerDamage = 25;
        }
        enemy.takeDamage(playerDamage);
        System.out.println("You attack the " + enemy.getName() + " for " + playerDamage + " damage!");
        eventManager.notify("COMBAT", "Player attacks " + enemy.getName() + " for " + playerDamage);

        if (!enemy.isAlive()) {
            System.out.println("The " + enemy.getName() + " has been defeated!");
            eventManager.notify("ENEMY_DEFEATED", enemy.getName());
            // Drop loot on death
            if (enemy.getName().equals("Dragon")) {
                currentRoom.addItem(new Item("dragon-scale", "A shimmering scale from the fallen dragon. It radiates power."));
                System.out.println("The dragon drops a dragon-scale!");
            }
            return;
        }

        // Enemy attacks player
        System.out.println(enemy.getName() + " HP: " + enemy.getHealth());
        player.takeDamage(enemy.getDamage());
        System.out.println("The " + enemy.getName() + " strikes back for " + enemy.getDamage() + " damage!");
        System.out.println("Your HP: " + player.getHealth() + "/100");
        eventManager.notify("PLAYER_DAMAGE", enemy.getName() + " deals " + enemy.getDamage() + " damage");

        // Check if player died
        if (!player.isAlive()) {
            System.out.println("\nYou have been slain by the " + enemy.getName() + "...");
            System.out.println("=== GAME OVER ===");
            eventManager.notify("GAME_OVER", "Slain by " + enemy.getName());
            running = false;
        }
    }

    private void printHelp() {
        System.out.println("Commands:");
        System.out.println("  look       - Look around the current room");
        System.out.println("  go <dir>   - Move in a direction (north, south, east, west)");
        System.out.println("  inventory  - Check your inventory");
        System.out.println("  take <item>- Pick up an item");
        System.out.println("  use <item> - Use an item from your inventory");
        System.out.println("  attack     - Attack an enemy in the room");
        System.out.println("  health     - Check your health");
        System.out.println("  help       - Show this help message");
        System.out.println("  quit       - Quit the game");
    }

    public boolean isRunning() {
        return running;
    }

    public Player getPlayer() {
        return player;
    }
}

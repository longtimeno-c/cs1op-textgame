// Factory pattern for creating enemies.
// Centralises enemy creation logic.
public class EnemyFactory {

    // Creates an enemy based on the given type string.
    public static Enemy createEnemy(String type) {
        switch (type.toLowerCase()) {
            case "goblin":
                return new Enemy("Goblin", 30, 5);
            case "skeleton":
                return new Enemy("Skeleton", 50, 10);
            case "dragon":
                return new Enemy("Dragon", 150, 25);
            default:
                System.out.println("Unknown enemy type: " + type);
                return null;
        }
    }
}

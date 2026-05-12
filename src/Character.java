// Abstract base class for all characters (player and enemies).
// Demonstrates inheritance — Player and Enemy both extend this class.
public abstract class Character {
    protected String name;
    protected int health;

    public Character(String name, int health) {
        this.name = name;
        this.health = health;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public void takeDamage(int amount) {
        this.health -= amount;
        if (this.health < 0) this.health = 0;
    }

    public boolean isAlive() {
        return health > 0;
    }

    // Each character type defines its own attack power.
    public abstract int getAttackPower();
}

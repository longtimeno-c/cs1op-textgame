// Represents an enemy in the game. Extends Character (inheritance).
public class Enemy extends Character {
    private int damage;

    public Enemy(String name, int health, int damage) {
        super(name, health);
        this.damage = damage;
    }

    @Override
    public int getAttackPower() {
        return damage;
    }

    public int getDamage() {
        return damage;
    }
}

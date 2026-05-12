import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests for the EnemyFactory class (Factory pattern).
public class EnemyFactoryTest {

    @Test
    void testCreateGoblin() {
        Enemy goblin = EnemyFactory.createEnemy("goblin");
        assertNotNull(goblin);
        assertEquals("Goblin", goblin.getName());
        assertEquals(30, goblin.getHealth());
        assertEquals(5, goblin.getDamage());
    }

    @Test
    void testCreateSkeleton() {
        Enemy skeleton = EnemyFactory.createEnemy("skeleton");
        assertNotNull(skeleton);
        assertEquals("Skeleton", skeleton.getName());
        assertEquals(50, skeleton.getHealth());
        assertEquals(10, skeleton.getDamage());
    }

    @Test
    void testCreateDragon() {
        Enemy dragon = EnemyFactory.createEnemy("dragon");
        assertNotNull(dragon);
        assertEquals("Dragon", dragon.getName());
        assertEquals(150, dragon.getHealth());
        assertEquals(25, dragon.getDamage());
    }

    @Test
    void testCreateUnknownReturnsNull() {
        Enemy unknown = EnemyFactory.createEnemy("troll");
        assertNull(unknown);
    }

    @Test
    void testCreateEnemyCaseInsensitive() {
        Enemy goblin = EnemyFactory.createEnemy("GOBLIN");
        assertNotNull(goblin);
        assertEquals("Goblin", goblin.getName());
    }
}

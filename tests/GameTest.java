import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests for the Game class (Singleton pattern).
public class GameTest {

    @Test
    void testSingletonReturnsSameInstance() {
        Game game1 = Game.getInstance();
        Game game2 = Game.getInstance();
        assertSame(game1, game2);
    }

    @Test
    void testSingletonNotNull() {
        Game game = Game.getInstance();
        assertNotNull(game);
    }
}

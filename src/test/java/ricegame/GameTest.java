package ricegame;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void testNewGameCreation() {
        Game game = new Game(42);
        assertNotNull(game.getMap());
        assertNotNull(game.getHuman());
        assertNotNull(game.getAi());
        assertEquals(1, game.getDay());
        assertFalse(game.isOver());
        assertNull(game.getWinner());
    }

    @Test
    void testPerformGatherWater() {
        Game game = new Game(42);
        Player human = game.getHuman();
        int initialWater = human.getWater();

        ActionResult result = game.perform(human, Action.gatherWater());

        assertTrue(result.ok());
        assertEquals(initialWater + Config.WATER_PER_GATHER, human.getWater());
    }

    @Test
    void testEndDay() {
        Game game = new Game(42);
        java.util.List<String> log = game.endDay();

        assertNotNull(log);
        assertFalse(log.isEmpty());
        assertEquals(2, game.getDay());
    }

    @Test
    void testSaveAndLoad() throws Exception {
        Game original = new Game(123);
        original.perform(original.getHuman(), Action.gatherWater());
        original.endDay();

        java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("test", ".txt");
        try {
            SaveManager.save(original, tempFile);
            Game loaded = SaveManager.load(tempFile);

            assertEquals(original.getDay(), loaded.getDay());
            assertEquals(original.getMap().count(Side.PLAYER), loaded.getMap().count(Side.PLAYER));
        } finally {
            java.nio.file.Files.deleteIfExists(tempFile);
        }
    }
}

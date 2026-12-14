package il.ac.tau.cs.software1.pacman;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import il.ac.tau.cs.software1.components.IComponent;
import il.ac.tau.cs.software1.components.ImageComponent;
import il.ac.tau.cs.software1.core.GameObject;
import il.ac.tau.cs.software1.inventory.Inventory;
import il.ac.tau.cs.software1.inventory.InventoryComponent;
import il.ac.tau.cs.software1.math.Vector2;

/*
 * Edge cases for Questions 11 - 12 inside the game: the player keeps its inventory as a
 * component, and collects a bonus only if it can still carry it (as in Assignment #2).
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class PacmanPlayerEdgeCasesTest {

    private static final String SCENE = "resources/scenes/second.txt";

    private static PacmanPlayer newPlayer() {
        return new PacmanPlayer(new PacmanGridComponent(1, 1));
    }

    private static Inventory inventoryOf(PacmanPlayer player) {
        return player.getComponent(InventoryComponent.class).getInventory();
    }

    private static void assertNotMoved(PacmanGameObject bonus, float x, float y) {
        Vector2 position = bonus.getTransformComponent().position;
        assertEquals(x, position.x, "a bonus that was not collected must stay where it was");
        assertEquals(y, position.y, "a bonus that was not collected must stay where it was");
    }

    // ----------------------------------------------------------- Question 11 (in the game)

    @Test
    void q11_playerImageIsInFrontOfEverythingElse() {
        PacmanPlayer player = newPlayer();
        PacmanBonusDot dot = new PacmanBonusDot(new PacmanGridComponent(2, 2));

        ImageComponent playerImage = player.getComponent(ImageComponent.class);
        ImageComponent dotImage = dot.getComponent(ImageComponent.class);

        assertEquals("player", playerImage.imageName);
        assertEquals(0.0f, playerImage.depth);
        assertEquals(ImageComponent.DEFAULT_DEPTH, dotImage.depth);
    }

    @Test
    void q11_gridComponentIsTheOneGivenToTheConstructor() {
        PacmanGridComponent cell = new PacmanGridComponent(4, 7);
        PacmanPlayer player = new PacmanPlayer(cell);

        assertSame(cell, player.getComponent(PacmanGridComponent.class));
        assertSame(player.getTransformComponent(), player.getComponent(IComponent.class));
    }

    @Test
    void q11_bonusesHaveNoInventory() {
        assertEquals(null, new PacmanBonusDot(new PacmanGridComponent()).getComponent(InventoryComponent.class));
        assertEquals(null, new PacmanBonusCherry(new PacmanGridComponent()).getComponent(InventoryComponent.class));
    }

    // ----------------------------------------------------------- Question 12

    @Test
    void q12_playerNoLongerHasAnInventoryFieldOrGetter() {
        for (Field field : PacmanPlayer.class.getDeclaredFields()) {
            assertFalse(InventoryComponent.class.isAssignableFrom(field.getType()),
                    "PacmanPlayer still has the field " + field.getName());
        }
        for (Method method : PacmanPlayer.class.getDeclaredMethods()) {
            assertFalse(method.getName().equals("getInventoryComponent"),
                    "PacmanPlayer still has the method getInventoryComponent");
        }
        for (Method method : PacmanPlayer.class.getMethods()) {
            assertFalse(method.getName().equals("getInventoryComponent"),
                    "PacmanPlayer still has the method getInventoryComponent");
        }
    }

    @Test
    void q12_newPlayerHasAnEmptyInventoryWithTheDefaultLimit() {
        InventoryComponent component = newPlayer().getComponent(InventoryComponent.class);

        assertNotNull(component);
        assertEquals(0, component.getInventory().getCurrentCount());
        assertEquals(0.0f, component.getInventory().getTotalWeight());
        assertEquals(10.0f, component.getMaxWeight());
    }

    @Test
    void q12_onHitUsesTheComponentThatGetComponentReturns() {
        // If onHit really asks for the component, changing the limit through getComponent
        // must change what onHit does
        PacmanPlayer player = newPlayer();
        player.getComponent(InventoryComponent.class).setMaxWeight(1.0f);
        PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(1, 1));
        PacmanBonusDot dot = new PacmanBonusDot(new PacmanGridComponent(1, 1));

        player.onHit(cherry); // weighs 2.0 > 1.0
        assertEquals(0, inventoryOf(player).getCurrentCount());
        assertEquals(0, player.getScore());

        player.onHit(dot); // weighs 1.0 <= 1.0
        assertEquals(1, inventoryOf(player).getCurrentCount());
        assertEquals(10, player.getScore());
    }

    @Test
    void q12_zeroLimitCollectsNothing() {
        PacmanPlayer player = newPlayer();
        player.getComponent(InventoryComponent.class).setMaxWeight(0.0f);

        player.onHit(new PacmanBonusDot(new PacmanGridComponent(1, 1)));
        player.onHit(new PacmanBonusCherry(new PacmanGridComponent(1, 1)));

        assertEquals(0, inventoryOf(player).getCurrentCount());
        assertEquals(0, player.getScore());
    }

    @Test
    void q12_collectingACherry() {
        PacmanPlayer player = newPlayer();
        PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(1, 1));

        player.onHit(cherry);

        assertEquals(1, inventoryOf(player).getCurrentCount());
        assertEquals(2.0f, inventoryOf(player).getTotalWeight());
        assertEquals(30, player.getScore());
        assertEquals(-100.0f, cherry.getTransformComponent().position.x);
        assertEquals(-100.0f, cherry.getTransformComponent().position.y);
        assertFalse(cherry.getShouldDelete());
    }

    @Test
    void q12_reachingTheLimitExactlyIsAllowed() {
        PacmanPlayer player = newPlayer();

        // 5 cherries weigh exactly 10.0
        for (int i = 0; i < 5; i++) {
            player.onHit(new PacmanBonusCherry(new PacmanGridComponent(1, 1)));
        }

        assertEquals(5, inventoryOf(player).getCurrentCount());
        assertEquals(10.0f, inventoryOf(player).getTotalWeight());
        assertEquals(150, player.getScore());
    }

    @Test
    void q12_fullInventoryRejectsEverythingAndLeavesTheBonusInPlace() {
        PacmanPlayer player = newPlayer();
        for (int i = 0; i < 5; i++) {
            player.onHit(new PacmanBonusCherry(new PacmanGridComponent(1, 1)));
        }
        PacmanBonusDot dot = new PacmanBonusDot(new PacmanGridComponent(3, 3));
        PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(4, 4));
        float dotX = dot.getTransformComponent().position.x;
        float dotY = dot.getTransformComponent().position.y;
        float cherryX = cherry.getTransformComponent().position.x;
        float cherryY = cherry.getTransformComponent().position.y;

        player.onHit(dot);
        player.onHit(cherry);

        assertEquals(5, inventoryOf(player).getCurrentCount());
        assertEquals(150, player.getScore());
        assertNotMoved(dot, dotX, dotY);
        assertNotMoved(cherry, cherryX, cherryY);
        assertFalse(dot.getShouldDelete());
        assertFalse(cherry.getShouldDelete());
    }

    @Test
    void q12_aCherryThatDoesNotFitDoesNotBlockALighterDot() {
        PacmanPlayer player = newPlayer();
        for (int i = 0; i < 9; i++) {
            player.onHit(new PacmanBonusDot(new PacmanGridComponent(1, 1)));
        }
        PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(5, 5));
        float cherryX = cherry.getTransformComponent().position.x;
        float cherryY = cherry.getTransformComponent().position.y;

        player.onHit(cherry); // 9 + 2 = 11 > 10: rejected
        assertEquals(9, inventoryOf(player).getCurrentCount());
        assertEquals(90, player.getScore());
        assertNotMoved(cherry, cherryX, cherryY);

        player.onHit(new PacmanBonusDot(new PacmanGridComponent(1, 1))); // 9 + 1 = 10: accepted
        assertEquals(10, inventoryOf(player).getCurrentCount());
        assertEquals(10.0f, inventoryOf(player).getTotalWeight());
        assertEquals(100, player.getScore());
    }

    @Test
    void q12_hittingAWallDoesNotTouchTheInventory() {
        PacmanPlayer player = newPlayer();
        InventoryComponent before = player.getComponent(InventoryComponent.class);

        player.onHit(new PacmanObstacle(new PacmanGridComponent(1, 2)));

        assertSame(before, player.getComponent(InventoryComponent.class));
        assertEquals(0, inventoryOf(player).getCurrentCount());
        assertEquals(0, player.getScore());
    }

    @Test
    void q12_hittingSomethingThatIsNotABonusCollectsNothing() {
        PacmanPlayer player = newPlayer();
        PacmanPlayer otherPlayer = new PacmanPlayer(new PacmanGridComponent(1, 1));
        GameObject plain = new PacmanGameObject(new PacmanGridComponent(1, 1));

        player.onHit(otherPlayer);
        player.onHit(plain);

        assertEquals(0, inventoryOf(player).getCurrentCount());
        assertEquals(0, player.getScore());
        assertEquals(0, inventoryOf(otherPlayer).getCurrentCount());
    }

    @Test
    void q12_playersHaveSeparateInventories() {
        PacmanPlayer first = newPlayer();
        PacmanPlayer second = newPlayer();

        assertNotSame(first.getComponent(InventoryComponent.class), second.getComponent(InventoryComponent.class));
        assertNotSame(inventoryOf(first), inventoryOf(second));

        first.onHit(new PacmanBonusDot(new PacmanGridComponent(1, 1)));
        second.getComponent(InventoryComponent.class).setMaxWeight(0.0f);

        assertEquals(1, inventoryOf(first).getCurrentCount());
        assertEquals(0, inventoryOf(second).getCurrentCount());
        assertEquals(10.0f, first.getComponent(InventoryComponent.class).getMaxWeight());
    }

    @Test
    void q12_collectingEveryBonusOfTheSceneFillsTheInventoryExactly() {
        List<PacmanGameObject> objects = PacmanSceneReader.readScene(SCENE);
        PacmanPlayer player = null;
        for (PacmanGameObject object : objects) {
            if (object instanceof PacmanPlayer) {
                player = (PacmanPlayer) object;
            }
        }
        assertNotNull(player);

        for (PacmanGameObject object : objects) {
            if (object instanceof PacmanBonus) {
                player.onHit(object);
            }
        }

        // There are many more dots than needed, so the inventory ends exactly full.
        // With d dots (1.0, 10 points) and c cherries (2.0, 30 points): d + 2c = 10, so
        // c = 10 - count, and the score is 10d + 30c = 100 + 10c.
        Inventory inventory = inventoryOf(player);
        int count = inventory.getCurrentCount();
        int cherries = 10 - count;
        assertEquals(10.0f, inventory.getTotalWeight());
        assertTrue(cherries >= 0 && cherries <= 3, "the scene has only 3 cherries");
        assertEquals(100 + 10 * cherries, player.getScore());

        // Exactly count bonuses were moved into the inventory position
        int moved = 0;
        for (PacmanGameObject object : objects) {
            if (object instanceof PacmanBonus && object.getTransformComponent().position.x == -100.0f) {
                moved++;
            }
        }
        assertEquals(count, moved);
    }
}

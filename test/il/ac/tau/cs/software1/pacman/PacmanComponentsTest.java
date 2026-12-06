package il.ac.tau.cs.software1.pacman;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import il.ac.tau.cs.software1.components.ImageComponent;
import il.ac.tau.cs.software1.inventory.Inventory;
import il.ac.tau.cs.software1.inventory.InventoryComponent;
import il.ac.tau.cs.software1.math.Vector2;

/*
 * Sanity checks for Questions 11 - 12, inside the game.
 * You are welcome to add tests of your own.
 *
 * These tests are "headless": they use the game objects directly, without opening a window
 * and without drawing anything. This is why they can run on a GitHub server that has no screen.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class PacmanComponentsTest {

    private static final String SCENE = "resources/scenes/second.txt";

    private static PacmanPlayer findPlayer(List<PacmanGameObject> objects) {
        for (PacmanGameObject object : objects) {
            if (object instanceof PacmanPlayer) {
                return (PacmanPlayer) object;
            }
        }
        return null;
    }

    // This one passes even before you write any code: the existing game loads without a screen
    @Test
    void sceneLoadsWithoutAWindow() {
        List<PacmanGameObject> objects = PacmanSceneReader.readScene(SCENE);

        assertEquals(733, objects.size());
        assertNotNull(findPlayer(objects));
    }

    // ----------------------------------------------------------- Question 11

    @Test
    void q11_gameObjectsFindTheirOwnComponents() {
        PacmanGridComponent cell = new PacmanGridComponent(3, 4);
        PacmanObstacle wall = new PacmanObstacle(cell);
        PacmanBonusDot dot = new PacmanBonusDot(new PacmanGridComponent(5, 6));
        PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(7, 8));

        assertEquals("wall", wall.getComponent(ImageComponent.class).imageName);
        assertEquals("bonus-dot", dot.getComponent(ImageComponent.class).imageName);
        assertEquals("bonus-cherry", cherry.getComponent(ImageComponent.class).imageName);
        assertSame(cell, wall.getComponent(PacmanGridComponent.class));
        assertNull(wall.getComponent(InventoryComponent.class));
    }

    // ----------------------------------------------------------- Question 12

    @Test
    void q12_playerHasAnInventoryComponent() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));

        InventoryComponent inventoryComponent = player.getComponent(InventoryComponent.class);

        assertNotNull(inventoryComponent);
        assertEquals(0, inventoryComponent.getInventory().getCurrentCount());
        // Every lookup returns the same component, and each player has a component of its own
        assertSame(inventoryComponent, player.getComponent(InventoryComponent.class));
        PacmanPlayer other = new PacmanPlayer(new PacmanGridComponent(2, 2));
        assertFalse(inventoryComponent == other.getComponent(InventoryComponent.class));
    }

    @Test
    void q12_hittingABonusStashesIt() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        PacmanBonusDot dot = new PacmanBonusDot(new PacmanGridComponent(1, 1));

        player.onHit(dot);

        Inventory inventory = player.getComponent(InventoryComponent.class).getInventory();
        Vector2 dotPosition = dot.getTransformComponent().position;
        assertEquals(1, inventory.getCurrentCount());
        assertEquals(10, player.getScore());
        assertEquals(-100.0f, dotPosition.x);
        assertEquals(-100.0f, dotPosition.y);
        assertFalse(dot.getShouldDelete(), "a collected bonus is moved away, not destroyed");
    }

    @Test
    void q12_playerStopsCollectingAtMaxWeight() {
        List<PacmanGameObject> objects = PacmanSceneReader.readScene(SCENE);
        PacmanPlayer player = findPlayer(objects);

        // Walk into every bonus dot of the scene: only 10 of them can be carried
        for (PacmanGameObject object : objects) {
            if (object instanceof PacmanBonusDot) {
                player.onHit(object);
            }
        }

        Inventory inventory = player.getComponent(InventoryComponent.class).getInventory();
        assertEquals(10, inventory.getCurrentCount());
        assertEquals(10.0f, inventory.getTotalWeight());
        assertEquals(100, player.getScore());
    }
}

package il.ac.tau.cs.software1.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import il.ac.tau.cs.software1.pacman.PacmanBonus;
import il.ac.tau.cs.software1.pacman.PacmanBonusCherry;
import il.ac.tau.cs.software1.pacman.PacmanBonusDot;
import il.ac.tau.cs.software1.pacman.PacmanGameObject;
import il.ac.tau.cs.software1.pacman.PacmanGridComponent;
import il.ac.tau.cs.software1.pacman.PacmanObstacle;
import il.ac.tau.cs.software1.pacman.PacmanPlayer;
import il.ac.tau.cs.software1.pacman.PacmanSceneReader;

/*
 * Sanity checks for Question 13 (GameObjects.findAll).
 * You are welcome to add tests of your own.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class GameObjectsTest {

    private static final String SCENE = "resources/scenes/second.txt";

    @Test
    void q13_findsThePlayerOfTheScene() {
        List<PacmanGameObject> objects = PacmanSceneReader.readScene(SCENE);

        // No cast is needed: findAll(objects, PacmanPlayer.class) returns a List<PacmanPlayer>
        List<PacmanPlayer> players = GameObjects.findAll(objects, PacmanPlayer.class);

        assertEquals(1, players.size());
        assertEquals(0, players.get(0).getScore());
    }

    @Test
    void q13_countsTheObjectsOfTheScene() {
        List<PacmanGameObject> objects = PacmanSceneReader.readScene(SCENE);

        assertEquals(488, GameObjects.findAll(objects, PacmanObstacle.class).size());
        assertEquals(241, GameObjects.findAll(objects, PacmanBonusDot.class).size());
        assertEquals(3, GameObjects.findAll(objects, PacmanBonusCherry.class).size());
        // Dots and cherries are both kinds of PacmanBonus, and everything in the scene is a GameObject
        assertEquals(244, GameObjects.findAll(objects, PacmanBonus.class).size());
        assertEquals(733, GameObjects.findAll(objects, GameObject.class).size());
    }

    @Test
    void q13_keepsTheOrderAndDoesNotChangeTheGivenList() {
        PacmanBonusDot firstDot = new PacmanBonusDot(new PacmanGridComponent(0, 0));
        PacmanObstacle wall = new PacmanObstacle(new PacmanGridComponent(1, 0));
        PacmanBonusDot secondDot = new PacmanBonusDot(new PacmanGridComponent(2, 0));
        List<GameObject> objects = new ArrayList<>();
        objects.add(firstDot);
        objects.add(wall);
        objects.add(secondDot);

        List<PacmanBonusDot> dots = GameObjects.findAll(objects, PacmanBonusDot.class);

        assertEquals(2, dots.size());
        assertSame(firstDot, dots.get(0));
        assertSame(secondDot, dots.get(1));
        assertEquals(3, objects.size());
    }

    @Test
    void q13_nothingFoundGivesAnEmptyList() {
        List<GameObject> objects = new ArrayList<>();
        objects.add(new PacmanObstacle(new PacmanGridComponent(0, 0)));

        assertTrue(GameObjects.findAll(objects, PacmanPlayer.class).isEmpty());
        assertTrue(GameObjects.findAll(new ArrayList<GameObject>(), GameObject.class).isEmpty());
    }
}

package il.ac.tau.cs.software1.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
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
 * Edge cases for Question 13 (GameObjects.findAll).
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class GameObjectsEdgeCasesTest {

    private static final String SCENE = "resources/scenes/second.txt";

    // A game object that is not a PacmanGameObject
    private static class Crate extends GameObject {
        @Override
        public void update() {
        }
    }

    private static PacmanGridComponent cell(int x) {
        return new PacmanGridComponent(x, 0);
    }

    @Test
    void q13_worksOnAnUnmodifiableList() {
        // List.of cannot be changed: if findAll tries to change its input, this throws
        PacmanBonusDot dot = new PacmanBonusDot(cell(0));
        PacmanObstacle wall = new PacmanObstacle(cell(1));
        List<GameObject> objects = List.of(dot, wall);

        List<PacmanObstacle> walls = GameObjects.findAll(objects, PacmanObstacle.class);

        assertEquals(1, walls.size());
        assertSame(wall, walls.get(0));
    }

    @Test
    void q13_returnsANewListEvenWhenEverythingMatches() {
        List<GameObject> objects = new ArrayList<>();
        objects.add(new PacmanObstacle(cell(0)));
        objects.add(new PacmanObstacle(cell(1)));

        List<GameObject> all = GameObjects.findAll(objects, GameObject.class);

        assertNotSame(objects, all);
        assertEquals(objects, all);
    }

    @Test
    void q13_changingTheResultDoesNotChangeTheGivenList() {
        PacmanObstacle wall = new PacmanObstacle(cell(0));
        PacmanBonusDot dot = new PacmanBonusDot(cell(1));
        List<GameObject> objects = new ArrayList<>();
        objects.add(wall);
        objects.add(dot);

        List<GameObject> all = GameObjects.findAll(objects, GameObject.class);
        all.clear();

        assertEquals(2, objects.size());
        assertSame(wall, objects.get(0));
        assertSame(dot, objects.get(1));
    }

    @Test
    void q13_givenListIsUnchangedInOrderAndContent() {
        PacmanBonusDot dot = new PacmanBonusDot(cell(0));
        PacmanObstacle wall = new PacmanObstacle(cell(1));
        PacmanBonusCherry cherry = new PacmanBonusCherry(cell(2));
        List<PacmanGameObject> objects = new ArrayList<>(List.of(dot, wall, cherry));
        List<PacmanGameObject> copy = new ArrayList<>(objects);

        GameObjects.findAll(objects, PacmanBonus.class);

        assertEquals(copy, objects);
    }

    @Test
    void q13_duplicatesAreKept() {
        PacmanBonusDot dot = new PacmanBonusDot(cell(0));
        PacmanObstacle wall = new PacmanObstacle(cell(1));
        List<GameObject> objects = new ArrayList<>();
        objects.add(dot);
        objects.add(wall);
        objects.add(dot);

        List<PacmanBonusDot> dots = GameObjects.findAll(objects, PacmanBonusDot.class);

        assertEquals(2, dots.size());
        assertSame(dot, dots.get(0));
        assertSame(dot, dots.get(1));
    }

    @Test
    void q13_superclassMatchesSubclassesInOrder() {
        PacmanBonusCherry cherry1 = new PacmanBonusCherry(cell(0));
        PacmanObstacle wall = new PacmanObstacle(cell(1));
        PacmanBonusDot dot = new PacmanBonusDot(cell(2));
        PacmanBonusCherry cherry2 = new PacmanBonusCherry(cell(3));
        List<PacmanGameObject> objects = List.of(cherry1, wall, dot, cherry2);

        List<PacmanBonus> bonuses = GameObjects.findAll(objects, PacmanBonus.class);

        assertEquals(List.of(cherry1, dot, cherry2), bonuses);
        assertEquals(List.of(cherry1, cherry2), GameObjects.findAll(objects, PacmanBonusCherry.class));
    }

    @Test
    void q13_objectsThatAreNotOfTheTypeAreExcluded() {
        Crate crate = new Crate();
        PacmanObstacle wall = new PacmanObstacle(cell(0));
        List<GameObject> objects = List.of(crate, wall);

        // A Crate is a GameObject, but not a PacmanGameObject
        assertEquals(List.of(wall), GameObjects.findAll(objects, PacmanGameObject.class));
        assertEquals(List.of(crate, wall), GameObjects.findAll(objects, GameObject.class));
    }

    @Test
    void q13_onlyNonMatchingObjectsGivesAnEmptyList() {
        List<GameObject> objects = List.of(new Crate(), new PacmanObstacle(cell(0)), new Crate());

        List<PacmanBonus> bonuses = GameObjects.findAll(objects, PacmanBonus.class);

        assertTrue(bonuses.isEmpty());
    }

    @Test
    void q13_findingPacmanGameObjectsInTheSceneReturnsAllOfThemInOrder() {
        List<PacmanGameObject> objects = PacmanSceneReader.readScene(SCENE);

        List<PacmanGameObject> all = GameObjects.findAll(objects, PacmanGameObject.class);

        assertEquals(objects, all);
        assertNotSame(objects, all);
    }

    @Test
    void q13_sceneCountsAddUp() {
        List<PacmanGameObject> objects = PacmanSceneReader.readScene(SCENE);

        int players = GameObjects.findAll(objects, PacmanPlayer.class).size();
        int walls = GameObjects.findAll(objects, PacmanObstacle.class).size();
        int bonuses = GameObjects.findAll(objects, PacmanBonus.class).size();

        assertEquals(objects.size(), players + walls + bonuses);
    }
}

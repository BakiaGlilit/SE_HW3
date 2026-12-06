package il.ac.tau.cs.software1.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * Sanity checks for Part D (Questions 14 - 15).
 * You are welcome to add tests of your own.
 *
 * List.of, Map.of and Set.of create collections that cannot be changed. If your method tries
 * to change its input, the test fails with an UnsupportedOperationException.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class CollectionsExerciseTest {

    // ----------------------------------------------------------- Question 14

    @Test
    void q14_processDicts() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("tt"), 'c', Set.of("gg")),
                Map.of('a', Set.of("kk", "mm"), 'b', Set.of("hh")),
                Map.of('a', Set.of("kk"), 'b', Set.of("yy")));

        // 'a' is mapped to "kk" in two dictionaries. 'b' appears in two dictionaries,
        // but it is not mapped to the same string in both of them.
        assertEquals(Map.of('a', 2, 'b', 1, 'c', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_processDictsCountsDictionaries() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('x', Set.of("a", "b"), 'y', Set.of("p")),
                Map.of('x', Set.of("a"), 'y', Set.of("q")),
                Map.of('x', Set.of("c", "a"), 'y', Set.of("r")));

        // 'x' is mapped to "a" in all three dictionaries, and 'y' to three different strings
        assertEquals(Map.of('x', 3, 'y', 1), CollectionsExercise.processDicts(mapsList));
    }

    // ----------------------------------------------------------- Question 15

    @Test
    void q15_weirdSort() {
        // The remainders modulo 7 are:     1, 2, 3, 3,  0
        List<Integer> numbers = List.of(1, 2, 3, 10, 14);

        // cos(3) < cos(2) < cos(1) < cos(0), and 3 stays before 10, as in the given list
        assertEquals(List.of(3, 10, 2, 1, 14), CollectionsExercise.weirdSort(numbers, 7));
    }

    @Test
    void q15_weirdSortReturnsANewList() {
        List<Integer> numbers = new ArrayList<>(List.of(5, 4, 3, 2, 1));

        List<Integer> sorted = CollectionsExercise.weirdSort(numbers, 11);

        assertEquals(List.of(3, 4, 2, 5, 1), sorted);
        assertEquals(List.of(5, 4, 3, 2, 1), numbers);
        assertNotSame(numbers, sorted);
    }
}

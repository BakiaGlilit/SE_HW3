package il.ac.tau.cs.software1.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * Edge cases for Part D (Questions 14 - 15).
 * Inputs built with List.of / Map.of / Set.of cannot be changed, so a method that tries to
 * change its input fails with an UnsupportedOperationException.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class CollectionsExerciseEdgeCasesTest {

    // ----------------------------------------------------------- Question 14

    @Test
    void q14_singleDictionary() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("x", "y", "z"), 'b', Set.of("w")));

        assertEquals(Map.of('a', 1, 'b', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_keyMappedOnlyToEmptySetsIsZero() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of(), 'b', Set.of("s")),
                Map.of('a', Set.of()));

        assertEquals(Map.of('a', 0, 'b', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_emptySetInOneDictionaryAndAStringInAnother() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of()),
                Map.of('a', Set.of("s")),
                Map.of('a', Set.of()));

        assertEquals(Map.of('a', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_sameStringUnderDifferentKeysIsCountedSeparately() {
        // "s" appears in all three dictionaries, but every time under a different key
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("s")),
                Map.of('b', Set.of("s")),
                Map.of('c', Set.of("s")));

        assertEquals(Map.of('a', 1, 'b', 1, 'c', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_keysAreCaseSensitive() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("s")),
                Map.of('A', Set.of("s")),
                Map.of('a', Set.of("s")));

        assertEquals(Map.of('a', 2, 'A', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_stringsAreComparedByContent() {
        // Two different String objects with the same characters are the same string
        String first = new String("kk");
        String second = new String("kk");
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of(first)),
                Map.of('a', Set.of(second)));

        assertEquals(Map.of('a', 2), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_largestCountIsTakenNotTheFirstOrTheLast() {
        // For 'a': "p" in 1 dictionary, "q" in 3, "r" in 2
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("p", "q")),
                Map.of('a', Set.of("q", "r")),
                Map.of('a', Set.of("r")),
                Map.of('a', Set.of("q")));

        assertEquals(Map.of('a', 3), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_valueIsNotTheNumberOfDictionariesWithTheKey() {
        // 'a' is in 4 dictionaries, but no string is shared by more than 2 of them
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("p")),
                Map.of('a', Set.of("q")),
                Map.of('a', Set.of("p")),
                Map.of('a', Set.of("q")));

        assertEquals(Map.of('a', 2), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_valueIsNotTheTotalNumberOfStrings() {
        // 'a' is mapped to 5 strings altogether, but each of them appears in a single dictionary
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("p", "q", "r")),
                Map.of('a', Set.of("s", "t")));

        assertEquals(Map.of('a', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_emptyDictionariesAddNothing() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of(),
                Map.of('z', Set.of("s")),
                Map.of());

        assertEquals(Map.of('z', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_onlyEmptyDictionariesGiveAnEmptyMap() {
        List<Map<Character, Set<String>>> mapsList = List.of(Map.of(), Map.of());

        assertTrue(CollectionsExercise.processDicts(mapsList).isEmpty());
    }

    @Test
    void q14_mutableInputIsNotChanged() {
        Map<Character, Set<String>> first = new HashMap<>();
        first.put('a', new HashSet<>(Set.of("kk", "mm")));
        first.put('b', new HashSet<>());
        Map<Character, Set<String>> second = new HashMap<>();
        second.put('a', new HashSet<>(Set.of("kk")));
        List<Map<Character, Set<String>>> mapsList = new ArrayList<>(List.of(first, second));

        Map<Character, Integer> result = CollectionsExercise.processDicts(mapsList);

        assertEquals(Map.of('a', 2, 'b', 0), result);
        assertEquals(2, mapsList.size());
        assertEquals(Map.of('a', Set.of("kk", "mm"), 'b', Set.of()), first);
        assertEquals(Map.of('a', Set.of("kk")), second);
    }

    @Test
    void q14_returnsANewMap() {
        Map<Character, Set<String>> only = new HashMap<>();
        only.put('a', new HashSet<>(Set.of("s")));
        List<Map<Character, Set<String>>> mapsList = new ArrayList<>(List.of(only));

        Map<Character, Integer> result = CollectionsExercise.processDicts(mapsList);
        assertNotSame(only, result);

        // A second call gives an equal result: nothing is kept between calls
        assertEquals(result, CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_manyDictionaries() {
        // 50 dictionaries: 'z' -> {"s" + (i % 5)} so each string appears in 10 of them,
        // and 'y' -> {"always"} in every dictionary whose index is even (25 of them)
        List<Map<Character, Set<String>>> mapsList = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Map<Character, Set<String>> dict = new HashMap<>();
            dict.put('z', Set.of("s" + (i % 5)));
            if (i % 2 == 0) {
                dict.put('y', Set.of("always", "only" + i));
            }
            mapsList.add(dict);
        }

        assertEquals(Map.of('z', 10, 'y', 25), CollectionsExercise.processDicts(mapsList));
    }

    // ----------------------------------------------------------- Question 15

    @Test
    void q15_emptyList() {
        List<Integer> sorted = CollectionsExercise.weirdSort(List.of(), 5);

        assertTrue(sorted.isEmpty());
    }

    @Test
    void q15_singleElement() {
        assertEquals(List.of(42), CollectionsExercise.weirdSort(List.of(42), 13));
    }

    @Test
    void q15_allNumbersWithTheSameRemainderKeepTheirOrder() {
        // modulo 7, all of these are 5
        assertEquals(List.of(12, 5, 19, 5, 26), CollectionsExercise.weirdSort(List.of(12, 5, 19, 5, 26), 7));
    }

    @Test
    void q15_primeTwo() {
        // remainders: 0 1 0 1 0 1, and cos(1) < cos(0): odd numbers first, each group in its order
        assertEquals(List.of(1, 3, 5, 4, 6, 0), CollectionsExercise.weirdSort(List.of(4, 1, 6, 3, 0, 5), 2));
    }

    @Test
    void q15_orderIsByCosineNotByRemainder() {
        // With p = 101 the remainders are the numbers themselves.
        // cos: 0 -> 1.00, 1 -> 0.54, 2 -> -0.42, 3 -> -0.99, 4 -> -0.65, 5 -> 0.28, 6 -> 0.96
        assertEquals(List.of(3, 4, 2, 5, 1, 6, 0),
                CollectionsExercise.weirdSort(List.of(0, 1, 2, 3, 4, 5, 6), 101));
    }

    @Test
    void q15_differentNumbersWithTheSameRemainderAreGroupedStably() {
        // modulo 7: 8 -> 1, 1 -> 1, 15 -> 1, 2 -> 2; cos(2) < cos(1)
        assertEquals(List.of(2, 8, 1, 15), CollectionsExercise.weirdSort(List.of(8, 1, 15, 2), 7));
    }

    @Test
    void q15_duplicatesAreKept() {
        // modulo 3: 3 -> 0, 1 -> 1, 2 -> 2; cos(2) < cos(1) < cos(0)
        assertEquals(List.of(2, 2, 1, 1, 3, 3), CollectionsExercise.weirdSort(List.of(3, 1, 2, 3, 1, 2), 3));
    }

    @Test
    void q15_largeNumbers() {
        // Integer.MAX_VALUE % 7 == 1, 3 % 7 == 3, 7 % 7 == 0
        assertEquals(List.of(3, Integer.MAX_VALUE, 7),
                CollectionsExercise.weirdSort(List.of(Integer.MAX_VALUE, 3, 7), 7));
    }

    @Test
    void q15_returnsANewListEvenWhenAlreadySorted() {
        List<Integer> numbers = new ArrayList<>(List.of(3, 2, 1, 0)); // already in order for p = 5

        List<Integer> sorted = CollectionsExercise.weirdSort(numbers, 5);

        assertEquals(List.of(3, 2, 1, 0), sorted);
        assertNotSame(numbers, sorted);
        sorted.clear();
        assertEquals(List.of(3, 2, 1, 0), numbers);
    }

    @Test
    void q15_randomListsSatisfyTheDefinition() {
        // Checks the definition directly instead of comparing with a fixed answer:
        // (1) the result is a permutation of the input,
        // (2) cos(a % p) never decreases along the result,
        // (3) numbers with the same remainder appear in the same relative order as in the input.
        Random random = new Random(2027);
        int[] primes = {2, 3, 5, 7, 11, 13, 31, 101};
        for (int round = 0; round < 200; round++) {
            int p = primes[random.nextInt(primes.length)];
            List<Integer> numbers = new ArrayList<>();
            int size = random.nextInt(40);
            for (int i = 0; i < size; i++) {
                numbers.add(random.nextInt(1000));
            }
            List<Integer> original = new ArrayList<>(numbers);

            List<Integer> sorted = CollectionsExercise.weirdSort(numbers, p);

            assertEquals(original, numbers, "the given list was changed");

            List<Integer> a = new ArrayList<>(original);
            List<Integer> b = new ArrayList<>(sorted);
            a.sort(null);
            b.sort(null);
            assertEquals(a, b, "the result is not a permutation of the input");

            for (int i = 1; i < sorted.size(); i++) {
                assertTrue(Math.cos(sorted.get(i - 1) % p) <= Math.cos(sorted.get(i) % p),
                        "out of order at index " + i + " for p = " + p + ": " + sorted);
            }

            for (int r = 0; r < p; r++) {
                List<Integer> inInput = new ArrayList<>();
                List<Integer> inResult = new ArrayList<>();
                for (int n : original) {
                    if (n % p == r) {
                        inInput.add(n);
                    }
                }
                for (int n : sorted) {
                    if (n % p == r) {
                        inResult.add(n);
                    }
                }
                assertEquals(inInput, inResult, "the order of the numbers with remainder " + r + " changed");
            }
        }
    }
}

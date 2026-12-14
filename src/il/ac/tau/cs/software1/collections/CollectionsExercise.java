package il.ac.tau.cs.software1.collections;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class CollectionsExercise {

	/*
	 * @pre: mapsList != null && mapsList.size() > 0
	 * @post: the given list and the maps in it are not changed
	 */
	public static Map<Character, Integer> processDicts(
			List<Map<Character, Set<String>>> mapsList) {

		Map<Character, Map<String, Integer>> counts = new HashMap<>();
		Map<Character, Integer> result = new HashMap<>();

		for (Map<Character, Set<String>> dict : mapsList) {
			for (Character c : dict.keySet()) {
				counts.putIfAbsent(c, new HashMap<>());
				result.putIfAbsent(c, 0);

				Map<String, Integer> frequencies = counts.get(c);

				for (String s : dict.get(c)) {
					int count = frequencies.getOrDefault(s, 0) + 1;
					frequencies.put(s, count);
					result.put(c, Math.max(result.get(c), count));
				}
			}
		}

		return result;
	}

	/*
	 * @pre: p is a prime number
	 * @pre: the numbers in lst are not negative
	 * @post: lst is not changed
	 */
	public static List<Integer> weirdSort(List<Integer> lst, int p) {
		List<Integer> result = new ArrayList<>(lst);

		Comparator<Integer> comparator = new Comparator<Integer>() {
			@Override
			public int compare(Integer a, Integer b) {
				return Double.compare(Math.cos(a % p), Math.cos(b % p));
			}
		};

		Collections.sort(result, comparator);
		return result;
	}
}

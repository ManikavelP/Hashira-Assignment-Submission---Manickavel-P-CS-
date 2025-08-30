package org.hashira.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to generate combinations of indices.
 */
public class CombinationGenerator {

    /**
     * Generates all combinations of k indices from a set of n (0 to n-1).
     * @param n The total number of items.
     * @param k The size of each combination.
     * @return A list of all combinations, where each combination is a list of indices.
     */
    public static List<List<Integer>> getCombinations(int n, int k) {
        List<List<Integer>> combinations = new ArrayList<>();
        generate(n, k, 0, new ArrayList<>(), combinations);
        return combinations;
    }

    private static void generate(int n, int k, int start, List<Integer> current, List<List<Integer>> combinations) {
        if (current.size() == k) {
            combinations.add(new ArrayList<>(current));
            return;
        }
        for (int i = start; i < n; i++) {
            current.add(i);
            generate(n, k, i + 1, current, combinations);
            current.remove(current.size() - 1); // Backtrack
        }
    }
}
package com.cocoonsilk.phase3;

import com.cocoonsilk.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 3 - "Implementing linear search and binary search".
 *
 *  Linear search : checks every product one by one. Works on UNSORTED data.   O(n)
 *  Binary search : halves the search range each step. Needs SORTED data.      O(log n)
 *
 * Both count comparisons so the UI can show the difference in efficiency.
 */
public class SearchAlgorithms {

    public static class SearchResult {
        public final String algorithm;
        public final List<Product> found = new ArrayList<>();
        public final List<String> steps = new ArrayList<>();
        public int comparisons;

        SearchResult(String algorithm) { this.algorithm = algorithm; }
    }

    /** Keyword search over name, variety, seller and market (case-insensitive). */
    public static SearchResult linearSearch(List<Product> products, String keyword) {
        SearchResult r = new SearchResult("Linear Search");
        String key = keyword.trim().toLowerCase();
        for (Product p : products) {
            r.comparisons++;
            String text = (p.getName() + " " + p.getVariety() + " " + p.getCategory() + " "
                    + p.getSeller() + " " + p.getMarket()).toLowerCase();
            if (text.contains(key)) {
                r.found.add(p);
                r.steps.add("Checked #" + p.getId() + " -> MATCH");
            } else {
                r.steps.add("Checked #" + p.getId() + " -> no");
            }
        }
        return r;
    }

    /**
     * Binary search by product ID.
     * IMPORTANT: 'sortedById' must already be sorted by ID (we sort it with merge sort first).
     */
    public static SearchResult binarySearchById(Product[] sortedById, int id) {
        SearchResult r = new SearchResult("Binary Search");
        int low = 0, high = sortedById.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;   // avoids overflow of (low+high)
            int midId = sortedById[mid].getId();
            r.comparisons++;
            if (midId == id) {
                r.steps.add("low=" + low + " high=" + high + " mid=" + mid + " (#" + midId + ") -> FOUND");
                r.found.add(sortedById[mid]);
                return r;
            } else if (midId < id) {
                r.steps.add("low=" + low + " high=" + high + " mid=" + mid + " (#" + midId + ") -> go RIGHT");
                low = mid + 1;
            } else {
                r.steps.add("low=" + low + " high=" + high + " mid=" + mid + " (#" + midId + ") -> go LEFT");
                high = mid - 1;
            }
        }
        r.steps.add("low > high -> NOT FOUND");
        return r;
    }

    /** Plain int versions used by the performance comparison. Return number of comparisons. */
    public static int linearSearchCount(int[] a, int key) {
        int c = 0;
        for (int v : a) {
            c++;
            if (v == key) return c;
        }
        return c;
    }

    public static int binarySearchCount(int[] sorted, int key) {
        int low = 0, high = sorted.length - 1, c = 0;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            c++;
            if (sorted[mid] == key) return c;
            if (sorted[mid] < key) low = mid + 1;
            else high = mid - 1;
        }
        return c;
    }
}

package com.cocoonsilk.phase3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * PHASE 3 - "Comparing performance conceptually (basic efficiency understanding)".
 *
 * Runs the same random data through insertion sort vs merge sort, and
 * linear search vs binary search, for growing input sizes, and records
 * comparisons + time next to the theoretical Big-O values.
 */
public class PerformanceAnalyzer {

    public static class Row {
        public int n;
        public long insertionComparisons, mergeComparisons;
        public double insertionMs, mergeMs;
        public int linearComparisons, binaryComparisons;
        public long nSquaredHalf;    // ~ n^2/4 average insertion sort comparisons
        public long nLogN;           // n log2 n
        public int log2n;
    }

    public static List<Row> compare(int[] sizes) {
        List<Row> rows = new ArrayList<>();
        Random random = new Random(42);   // fixed seed -> same result every run (good for viva demo)

        for (int n : sizes) {
            Integer[] data = new Integer[n];
            for (int i = 0; i < n; i++) data[i] = random.nextInt(n * 10);

            Integer[] forInsertion = Arrays.copyOf(data, n);
            Integer[] forMerge = Arrays.copyOf(data, n);
            SortAlgorithms.SortStats ins = SortAlgorithms.insertionSort(forInsertion, Comparator.naturalOrder());
            SortAlgorithms.SortStats mer = SortAlgorithms.mergeSort(forMerge, Comparator.naturalOrder());

            int[] unsorted = new int[n];
            int[] sorted = new int[n];
            for (int i = 0; i < n; i++) {
                unsorted[i] = data[i];
                sorted[i] = forMerge[i];
            }
            int key = -1;   // worst case: value not present

            Row r = new Row();
            r.n = n;
            r.insertionComparisons = ins.comparisons;
            r.mergeComparisons = mer.comparisons;
            r.insertionMs = ins.timeNanos / 1_000_000.0;
            r.mergeMs = mer.timeNanos / 1_000_000.0;
            r.linearComparisons = SearchAlgorithms.linearSearchCount(unsorted, key);
            r.binaryComparisons = SearchAlgorithms.binarySearchCount(sorted, key);
            r.nSquaredHalf = (long) n * n / 4;
            r.log2n = (int) Math.ceil(Math.log(n) / Math.log(2));
            r.nLogN = (long) Math.ceil(n * (Math.log(n) / Math.log(2)));
            rows.add(r);
        }
        return rows;
    }
}

package com.cocoonsilk.phase3;

import com.cocoonsilk.model.Product;

import java.util.Comparator;

/**
 * PHASE 3 - "Applying sorting techniques (choose 1-2: merge sort / quick sort / insertion sort)".
 *
 * We implement TWO:
 *   Insertion sort : simple, in-place, stable. Best O(n) (already sorted), worst O(n^2).
 *   Merge sort     : divide & conquer, stable, always O(n log n), needs O(n) extra space.
 *
 * Both work on any Comparator, so the catalogue can be sorted by price, quantity, grade, name, ID.
 * Both count comparisons for the performance comparison screen.
 */
public class SortAlgorithms {

    public static class SortStats {
        public final String algorithm;
        public long comparisons;
        public long timeNanos;

        SortStats(String algorithm) { this.algorithm = algorithm; }
    }

    // ------------------------- INSERTION SORT -------------------------

    public static <T> SortStats insertionSort(T[] a, Comparator<T> cmp) {
        SortStats s = new SortStats("Insertion Sort");
        long start = System.nanoTime();
        for (int i = 1; i < a.length; i++) {
            T key = a[i];
            int j = i - 1;
            // shift bigger elements one place to the right
            while (j >= 0) {
                s.comparisons++;
                if (cmp.compare(a[j], key) > 0) {
                    a[j + 1] = a[j];
                    j--;
                } else {
                    break;
                }
            }
            a[j + 1] = key;
        }
        s.timeNanos = System.nanoTime() - start;
        return s;
    }

    // ------------------------- MERGE SORT -------------------------

    public static <T> SortStats mergeSort(T[] a, Comparator<T> cmp) {
        SortStats s = new SortStats("Merge Sort");
        long start = System.nanoTime();
        if (a.length > 1) {
            @SuppressWarnings("unchecked")
            T[] temp = (T[]) new Object[a.length];
            mergeSort(a, temp, 0, a.length - 1, cmp, s);
        }
        s.timeNanos = System.nanoTime() - start;
        return s;
    }

    private static <T> void mergeSort(T[] a, T[] temp, int left, int right, Comparator<T> cmp, SortStats s) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        mergeSort(a, temp, left, mid, cmp, s);        // sort left half
        mergeSort(a, temp, mid + 1, right, cmp, s);   // sort right half
        merge(a, temp, left, mid, right, cmp, s);     // merge both halves
    }

    private static <T> void merge(T[] a, T[] temp, int left, int mid, int right, Comparator<T> cmp, SortStats s) {
        int i = left, j = mid + 1, k = left;
        while (i <= mid && j <= right) {
            s.comparisons++;
            if (cmp.compare(a[i], a[j]) <= 0) temp[k++] = a[i++];   // <= keeps it stable
            else temp[k++] = a[j++];
        }
        while (i <= mid) temp[k++] = a[i++];
        while (j <= right) temp[k++] = a[j++];
        for (k = left; k <= right; k++) a[k] = temp[k];
    }

    // ------------------------- COMPARATORS -------------------------

    /** Returns a comparator for a field name used by the UI. */
    public static Comparator<Product> comparatorFor(String field, boolean ascending) {
        Comparator<Product> c;
        switch (field == null ? "id" : field) {
            case "price":    c = Comparator.comparingDouble(Product::getPricePerKg); break;
            case "quantity": c = Comparator.comparingDouble(Product::getQuantityKg); break;
            case "value":    c = Comparator.comparingDouble(Product::totalValue); break;
            case "grade":    c = Comparator.comparing(Product::getGrade); break;
            case "name":     c = Comparator.comparing(p -> p.getName().toLowerCase()); break;
            case "id":       c = Comparator.comparingInt(Product::getId); break;
            default: throw new IllegalArgumentException("Cannot sort by '" + field + "'");
        }
        return ascending ? c : c.reversed();
    }
}

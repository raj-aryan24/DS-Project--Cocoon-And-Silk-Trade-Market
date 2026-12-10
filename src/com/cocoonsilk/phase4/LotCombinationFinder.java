package com.cocoonsilk.phase4;

import com.cocoonsilk.model.Product;
import com.cocoonsilk.phase3.SortAlgorithms;

import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 4 - BACKTRACKING: "Exact Quantity Lot Finder" (Subset Sum).
 *
 * Problem : A reeling unit needs EXACTLY T kg of cocoons/silk, made up of whole lots.
 *           Find every combination of lots whose quantities add up to exactly T.
 *
 * Backtracking : build a combination one lot at a time.
 *    - CHOOSE  : add the next lot to the current combination
 *    - EXPLORE : recurse with the remaining target
 *    - UN-CHOOSE (backtrack) : remove the lot and try the next one
 * Pruning : lots are sorted by quantity, so once a lot is bigger than the remaining
 *           target, all later lots are too - we stop that branch immediately.
 *
 * Worst case O(2^n), but pruning cuts most branches in practice.
 */
public class LotCombinationFinder {

    public static class Result {
        public final List<List<Product>> combinations = new ArrayList<>();
        public int target, nodesExplored, branchesPruned;
        public boolean limitReached;
    }

    public static Result find(List<Product> lots, String category, int targetKg, int maxSolutions) {
        if (targetKg <= 0) throw new IllegalArgumentException("Required quantity must be more than 0 kg");

        List<Product> candidates = new ArrayList<>();
        for (Product p : lots) {
            boolean ok = category == null || category.isEmpty() || p.getCategory().equalsIgnoreCase(category);
            if (ok && Math.round(p.getQuantityKg()) > 0) candidates.add(p);
        }
        Product[] arr = candidates.toArray(new Product[0]);
        SortAlgorithms.mergeSort(arr, SortAlgorithms.comparatorFor("quantity", true));

        Result r = new Result();
        r.target = targetKg;
        backtrack(arr, 0, targetKg, new ArrayList<>(), r, maxSolutions);
        return r;
    }

    private static void backtrack(Product[] lots, int start, int remaining,
                                  List<Product> current, Result r, int maxSolutions) {
        r.nodesExplored++;
        if (remaining == 0) {                         // found a valid combination
            r.combinations.add(new ArrayList<>(current));
            if (r.combinations.size() >= maxSolutions) r.limitReached = true;
            return;
        }
        for (int i = start; i < lots.length && !r.limitReached; i++) {
            int qty = (int) Math.round(lots[i].getQuantityKg());
            if (qty > remaining) {                    // PRUNE: sorted, so the rest are bigger too
                r.branchesPruned++;
                break;
            }
            current.add(lots[i]);                     // choose
            backtrack(lots, i + 1, remaining - qty, current, r, maxSolutions);   // explore
            current.remove(current.size() - 1);       // un-choose (backtrack)
        }
    }
}

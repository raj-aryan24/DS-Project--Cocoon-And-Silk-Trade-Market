package com.cocoonsilk.phase4;

import com.cocoonsilk.model.Product;
import com.cocoonsilk.phase3.SortAlgorithms;

import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 4 - GREEDY TECHNIQUE: "Smart Buy within Budget" (Fractional Knapsack idea).
 *
 * Problem : A buyer has a budget (Rs.) and wants the MAXIMUM kilograms of a product type
 *           (e.g. Mulberry Cocoon). Lots can be bought partially (any number of kg).
 * Greedy choice : always buy from the CHEAPEST lot (lowest Rs./kg) first, as much as possible,
 *                 then the next cheapest, until the budget runs out.
 * Why it is optimal : every rupee spent buys the most kg possible at that moment, and since
 *                 lots can be split, no later choice can do better.
 * Complexity : O(n log n) for sorting (we reuse our own MERGE SORT from Phase 3) + O(n) scan.
 */
public class GreedyBuyer {

    public static class Item {
        public final Product lot;
        public final double kg;
        public final double cost;

        Item(Product lot, double kg, double cost) {
            this.lot = lot;
            this.kg = kg;
            this.cost = cost;
        }
    }

    public static class Plan {
        public final List<Item> items = new ArrayList<>();
        public double totalKg, totalCost, budget, remainingBudget;
        public final List<String> steps = new ArrayList<>();
    }

    /**
     * @param category "Cocoon", "Silk" or "" for any
     * @param variety  "Mulberry", "Tasar", "Eri", "Muga" or "" for any
     */
    public static Plan maxKgWithinBudget(List<Product> lots, String category, String variety, double budget) {
        if (budget <= 0) throw new IllegalArgumentException("Budget must be more than 0");

        // 1. filter candidate lots (copies, so the real stock is never changed here)
        List<Product> candidates = new ArrayList<>();
        for (Product p : lots) {
            boolean catOk = category == null || category.isEmpty() || p.getCategory().equalsIgnoreCase(category);
            boolean varOk = variety == null || variety.isEmpty() || p.getVariety().equalsIgnoreCase(variety);
            if (catOk && varOk && p.getQuantityKg() > 0) candidates.add(p.copy());
        }

        // 2. sort by price per kg (cheapest first) using our merge sort
        Product[] arr = candidates.toArray(new Product[0]);
        SortAlgorithms.mergeSort(arr, SortAlgorithms.comparatorFor("price", true));

        // 3. greedy selection
        Plan plan = new Plan();
        plan.budget = budget;
        double money = budget;
        for (Product p : arr) {
            if (money <= 0.0001) break;
            double affordableKg = money / p.getPricePerKg();
            double kg = Math.min(affordableKg, p.getQuantityKg());
            kg = Math.floor(kg * 100) / 100.0;   // round down to 10 g
            if (kg <= 0) continue;
            double cost = kg * p.getPricePerKg();
            plan.items.add(new Item(p, kg, cost));
            plan.totalKg += kg;
            plan.totalCost += cost;
            money -= cost;
            plan.steps.add(String.format("Cheapest left: #%d at Rs.%.0f/kg -> take %.2f kg%s (Rs.%.2f). Budget left Rs.%.2f",
                    p.getId(), p.getPricePerKg(), kg,
                    kg < p.getQuantityKg() ? " (part of lot)" : " (full lot)", cost, money));
        }
        plan.remainingBudget = money;
        if (plan.items.isEmpty()) plan.steps.add("No matching lot is affordable with this budget.");
        return plan;
    }
}

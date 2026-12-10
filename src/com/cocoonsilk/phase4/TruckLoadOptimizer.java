package com.cocoonsilk.phase4;

import com.cocoonsilk.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 4 - DYNAMIC PROGRAMMING: "Truck Load Optimizer" (0/1 Knapsack).
 *
 * Problem : A transporter's truck can carry at most W kg. Each lot must be taken WHOLE
 *           (cocoons are packed in sealed bags - no splitting). Choose lots so that the
 *           total VALUE (Rs.) carried is maximum without exceeding W.
 *
 * Greedy does NOT work here (taking the most valuable-per-kg lot first can waste space),
 * so we use DP:
 *     dp[i][w] = best value using the first i lots with capacity w
 *     dp[i][w] = max( dp[i-1][w],                                 // skip lot i
 *                     dp[i-1][w - weight_i] + value_i )           // take lot i (if it fits)
 * Then we walk back through the table to find which lots were chosen.
 *
 * Complexity : O(n * W) time and space.
 */
public class TruckLoadOptimizer {

    public static final int MAX_CAPACITY = 10_000;

    public static class Result {
        public final List<Product> chosen = new ArrayList<>();
        public int capacity, usedKg, tableCells;
        public double totalValue;
        public int lotsConsidered;
    }

    public static Result optimize(List<Product> lots, int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Truck capacity must be more than 0 kg");
        if (capacity > MAX_CAPACITY) throw new IllegalArgumentException("Capacity limited to " + MAX_CAPACITY + " kg for this demo");

        List<Product> items = new ArrayList<>();
        for (Product p : lots) if (p.getQuantityKg() >= 1) items.add(p);

        int n = items.size();
        int[] weight = new int[n];
        double[] value = new double[n];
        for (int i = 0; i < n; i++) {
            weight[i] = (int) Math.round(items.get(i).getQuantityKg());
            value[i] = items.get(i).totalValue();
        }

        double[][] dp = new double[n + 1][capacity + 1];
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {
                dp[i][w] = dp[i - 1][w];                                   // skip
                if (weight[i - 1] <= w) {
                    double take = dp[i - 1][w - weight[i - 1]] + value[i - 1];
                    if (take > dp[i][w]) dp[i][w] = take;                  // take
                }
            }
        }

        // backtrack through the table to find chosen lots
        Result r = new Result();
        int w = capacity;
        for (int i = n; i >= 1; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                r.chosen.add(0, items.get(i - 1));
                r.usedKg += weight[i - 1];
                w -= weight[i - 1];
            }
        }
        r.capacity = capacity;
        r.totalValue = dp[n][capacity];
        r.tableCells = (n + 1) * (capacity + 1);
        r.lotsConsidered = n;
        return r;
    }
}

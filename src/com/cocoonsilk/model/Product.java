package com.cocoonsilk.model;

import com.cocoonsilk.server.Json;

/**
 * PHASE 1 - "Defining project input data (list of elements/records)".
 *
 * A Product is one record (one lot) listed on the Cocoon and Silk Marketplace.
 * Every data structure in this project stores these records.
 */
public class Product {

    private final int id;
    private final String name;
    private final String category;   // "Cocoon" or "Silk"
    private final String variety;    // Mulberry, Tasar, Eri, Muga
    private final String grade;      // A, B, C
    private double pricePerKg;       // in Rupees
    private double quantityKg;       // stock available
    private final String seller;
    private final String market;     // market/town where the lot is available

    public Product(int id, String name, String category, String variety, String grade,
                   double pricePerKg, double quantityKg, String seller, String market) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.variety = variety;
        this.grade = grade;
        this.pricePerKg = pricePerKg;
        this.quantityKg = quantityKg;
        this.seller = seller;
        this.market = market;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getVariety() { return variety; }
    public String getGrade() { return grade; }
    public double getPricePerKg() { return pricePerKg; }
    public double getQuantityKg() { return quantityKg; }
    public String getSeller() { return seller; }
    public String getMarket() { return market; }

    public void setPricePerKg(double pricePerKg) { this.pricePerKg = pricePerKg; }
    public void setQuantityKg(double quantityKg) { this.quantityKg = quantityKg; }

    /** Total value of the lot = price per kg x quantity. */
    public double totalValue() {
        return pricePerKg * quantityKg;
    }

    /** Creates an independent copy (used by undo and by algorithms that must not change stock). */
    public Product copy() {
        return new Product(id, name, category, variety, grade, pricePerKg, quantityKg, seller, market);
    }

    public String toJson() {
        return new Json()
                .put("id", id)
                .put("name", name)
                .put("category", category)
                .put("variety", variety)
                .put("grade", grade)
                .put("pricePerKg", pricePerKg)
                .put("quantityKg", quantityKg)
                .put("seller", seller)
                .put("market", market)
                .put("totalValue", totalValue())
                .toString();
    }

    @Override
    public String toString() {
        return String.format("#%d %-30s %-6s %-8s Grade %s  Rs.%.0f/kg  %.0f kg  [%s, %s]",
                id, name, category, variety, grade, pricePerKg, quantityKg, seller, market);
    }
}

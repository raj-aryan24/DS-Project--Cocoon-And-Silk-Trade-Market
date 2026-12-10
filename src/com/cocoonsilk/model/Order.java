package com.cocoonsilk.model;

import com.cocoonsilk.server.Json;

/**
 * A buyer's order. Orders wait in a QUEUE (first come, first served) until processed.
 */
public class Order {

    public enum Status { PENDING, COMPLETED, REJECTED }

    private final int id;
    private final String buyer;
    private final int productId;
    private final String productName;
    private final double quantityKg;
    private final double amount;        // bill amount calculated with the expression evaluator
    private final String billExpression;
    private Status status = Status.PENDING;
    private String remark = "Waiting in queue";

    public Order(int id, String buyer, int productId, String productName,
                 double quantityKg, double amount, String billExpression) {
        this.id = id;
        this.buyer = buyer;
        this.productId = productId;
        this.productName = productName;
        this.quantityKg = quantityKg;
        this.amount = amount;
        this.billExpression = billExpression;
    }

    public int getId() { return id; }
    public String getBuyer() { return buyer; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getQuantityKg() { return quantityKg; }
    public double getAmount() { return amount; }
    public Status getStatus() { return status; }
    public String getRemark() { return remark; }

    public void complete(String remark) { this.status = Status.COMPLETED; this.remark = remark; }
    public void reject(String remark) { this.status = Status.REJECTED; this.remark = remark; }

    public String toJson() {
        return new Json()
                .put("id", id)
                .put("buyer", buyer)
                .put("productId", productId)
                .put("productName", productName)
                .put("quantityKg", quantityKg)
                .put("amount", amount)
                .put("billExpression", billExpression)
                .put("status", status.name())
                .put("remark", remark)
                .toString();
    }
}

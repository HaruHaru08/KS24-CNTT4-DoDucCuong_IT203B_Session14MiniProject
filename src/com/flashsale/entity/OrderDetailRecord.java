package com.flashsale.entity;

public class OrderDetailRecord {
    private final int productId;
    private final int quantity;
    private final double unitPrice;

    public OrderDetailRecord(int productId, int quantity, double unitPrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
}

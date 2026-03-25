package com.flashsale.entity;

public class LockedProduct {
    private final int id;
    private final String name;
    private final String category;
    private final double price;
    private final int quantity;

    public LockedProduct(int id, String name, String category, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}

package com.flashsale.entity;

public class BuyerSummary {
    private final String username;
    private final int totalItems;
    private final double totalSpent;

    public BuyerSummary(String username, int totalItems, double totalSpent) {
        this.username = username;
        this.totalItems = totalItems;
        this.totalSpent = totalSpent;
    }

    public String getUsername() {
        return username;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public double getTotalSpent() {
        return totalSpent;
    }
}

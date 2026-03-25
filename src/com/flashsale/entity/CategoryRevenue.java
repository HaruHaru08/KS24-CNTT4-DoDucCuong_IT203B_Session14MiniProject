package com.flashsale.entity;

public class CategoryRevenue {
    private final String category;
    private final int totalUnitsSold;
    private final double revenue;

    public CategoryRevenue(String category, int totalUnitsSold, double revenue) {
        this.category = category;
        this.totalUnitsSold = totalUnitsSold;
        this.revenue = revenue;
    }

    public String getCategory() {
        return category;
    }

    public int getTotalUnitsSold() {
        return totalUnitsSold;
    }

    public double getRevenue() {
        return revenue;
    }
}

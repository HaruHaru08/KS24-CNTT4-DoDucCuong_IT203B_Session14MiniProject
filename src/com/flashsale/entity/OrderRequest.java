package com.flashsale.entity;

import java.util.List;

public class OrderRequest {
    private final int userId;
    private final List<OrderItem> items;

    public OrderRequest(int userId, List<OrderItem> items) {
        this.userId = userId;
        this.items = List.copyOf(items);
    }

    public int getUserId() {
        return userId;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}

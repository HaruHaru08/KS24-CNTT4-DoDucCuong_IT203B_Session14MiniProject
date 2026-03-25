package com.flashsale.entity;

public class OrderResult {
    private final boolean success;
    private final String message;
    private final Integer orderId;

    public OrderResult(boolean success, String message, Integer orderId) {
        this.success = success;
        this.message = message;
        this.orderId = orderId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Integer getOrderId() {
        return orderId;
    }
}

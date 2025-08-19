package com.example.orders.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String orderId;
    private String customerId;
    private List<Item> items = new ArrayList<>();
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private OrderStatus status = OrderStatus.PENDING;
    private BigDecimal amountPaid = BigDecimal.ZERO;
    private final List<String> eventHistory = new ArrayList<>();

    public Order() {}

    public Order(String orderId, String customerId, List<Item> items, BigDecimal totalAmount) {
        this.orderId = orderId;
        this.customerId = customerId;
        if (items != null) this.items = new ArrayList<>(items);
        if (totalAmount != null) this.totalAmount = totalAmount;
        addHistory("Order created");
    }

    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public List<Item> getItems() { return items; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public List<String> getEventHistory() { return eventHistory; }

    public void setStatus(OrderStatus status) { this.status = status; }
    public void addPayment(BigDecimal amount) { this.amountPaid = this.amountPaid.add(amount); }
    public void addHistory(String msg) { eventHistory.add(Instant.now() + " - " + msg); }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", items=" + items +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", amountPaid=" + amountPaid +
                '}';
    }
}

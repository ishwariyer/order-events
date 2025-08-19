package com.example.orders.events;

import java.math.BigDecimal;

public class PaymentReceivedEvent extends Event {
    private String orderId;
    private BigDecimal amountPaid;

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
}

package com.example.orders.observer;

import com.example.orders.domain.Order;

public class AlertObserver implements EventObserver {
    @Override
    public void onEventProcessed(com.example.orders.events.Event event, Order orderBefore, Order orderAfter) {
        // no-op
    }

    @Override
    public void onStatusChanged(Order order, String oldStatus, String newStatus) {
        System.out.println("[ALERT] Sending alert for Order " + order.getOrderId()
                + ": Status changed to " + newStatus);
    }
}

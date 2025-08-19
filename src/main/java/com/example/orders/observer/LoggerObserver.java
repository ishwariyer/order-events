package com.example.orders.observer;

import com.example.orders.domain.Order;
import com.example.orders.events.Event;

public class LoggerObserver implements EventObserver {

    @Override
    public void onEventProcessed(Event event, Order orderBefore, Order orderAfter) {
        String orderId = (orderAfter != null) ? orderAfter.getOrderId() : (orderBefore != null ? orderBefore.getOrderId() : "N/A");
        System.out.println("[Logger] Processed event " + (event != null ? event.getEventType() : "null")
                + " for order " + orderId);
    }

    @Override
    public void onStatusChanged(Order order, String oldStatus, String newStatus) {
        System.out.println("[Logger] Order " + order.getOrderId() + " status: " + oldStatus + " -> " + newStatus);
    }
}

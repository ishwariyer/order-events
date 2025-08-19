package com.example.orders.observer;

import com.example.orders.domain.Order;
import com.example.orders.events.Event;

public interface EventObserver {
    void onEventProcessed(Event event, Order orderBefore, Order orderAfter);
    void onStatusChanged(Order order, String oldStatus, String newStatus);
}

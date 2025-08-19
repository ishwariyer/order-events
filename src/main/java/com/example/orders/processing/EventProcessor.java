package com.example.orders.processing;

import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import com.example.orders.events.*;
import com.example.orders.observer.EventObserver;

import java.math.BigDecimal;
import java.util.*;

public class EventProcessor {

    private final Map<String, Order> orders = new HashMap<>();
    private final List<EventObserver> observers = new ArrayList<>();

    public void registerObserver(EventObserver observer) {
        observers.add(observer);
    }

    public Collection<Order> getAllOrders() {
        return orders.values();
    }

    public Optional<Order> getOrder(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    public void process(Event e) {
        if (e == null) return;
        Order before = null;
        Order after = null;

        if (e instanceof OrderCreatedEvent oce) {
            after = handleOrderCreated(oce);
        } else if (e instanceof PaymentReceivedEvent pre) {
            before = getOrder(pre.getOrderId()).orElse(null);
            after = handlePayment(pre);
        } else if (e instanceof ShippingScheduledEvent sse) {
            before = getOrder(sse.getOrderId()).orElse(null);
            after = handleShipping(sse);
        } else if (e instanceof OrderCancelledEvent oce2) {
            before = getOrder(oce2.getOrderId()).orElse(null);
            after = handleCancellation(oce2);
        } else {
            System.out.println("[WARN] Unknown or unsupported event type: " + e.getEventType());
            return;
        }

        for (EventObserver ob : observers) {
            ob.onEventProcessed(e, before, after);
        }
    }

    private Order handleOrderCreated(OrderCreatedEvent e) {
        if (orders.containsKey(e.getOrderId())) {
            System.out.println("[WARN] Order already exists: " + e.getOrderId());
            return orders.get(e.getOrderId());
        }
        Order order = new Order(e.getOrderId(), e.getCustomerId(), e.getItems(), e.getTotalAmount());
        orders.put(e.getOrderId(), order);
        return order;
    }

    private Order handlePayment(PaymentReceivedEvent e) {
        Order order = orders.get(e.getOrderId());
        if (order == null) {
            System.out.println("[WARN] Payment for unknown order: " + e.getOrderId());
            return null;
        }
        BigDecimal amount = e.getAmountPaid() == null ? BigDecimal.ZERO : e.getAmountPaid();
        order.addPayment(amount);
        order.addHistory("Payment received: " + amount);

        OrderStatus old = order.getStatus();
        int cmp = order.getAmountPaid().compareTo(order.getTotalAmount());
        if (cmp < 0 && order.getAmountPaid().compareTo(BigDecimal.ZERO) > 0) {
            order.setStatus(OrderStatus.PARTIALLY_PAID);
        } else if (cmp >= 0) {
            order.setStatus(OrderStatus.PAID);
        }
        notifyStatusChangeIfNeeded(order, old);
        return order;
    }

    private Order handleShipping(ShippingScheduledEvent e) {
        Order order = orders.get(e.getOrderId());
        if (order == null) {
            System.out.println("[WARN] Shipping scheduled for unknown order: " + e.getOrderId());
            return null;
        }
        order.addHistory("Shipping scheduled for " + e.getShippingDate());
        OrderStatus old = order.getStatus();
        order.setStatus(OrderStatus.SHIPPED);
        notifyStatusChangeIfNeeded(order, old);
        return order;
    }

    private Order handleCancellation(OrderCancelledEvent e) {
        Order order = orders.get(e.getOrderId());
        if (order == null) {
            System.out.println("[WARN] Cancellation for unknown order: " + e.getOrderId());
            return null;
        }
        order.addHistory("Order cancelled: " + e.getReason());
        OrderStatus old = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        notifyStatusChangeIfNeeded(order, old);
        return order;
    }

    private void notifyStatusChangeIfNeeded(Order order, OrderStatus old) {
        if (old != order.getStatus()) {
            for (EventObserver ob : observers) {
                ob.onStatusChanged(order, old.name(), order.getStatus().name());
            }
        }
    }
}

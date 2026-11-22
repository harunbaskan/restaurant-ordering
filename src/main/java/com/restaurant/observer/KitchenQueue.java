package com.restaurant.observer;

import com.restaurant.exception.OrderNotInKitchenException;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;

import java.util.ArrayList;
import java.util.List;

/** Observer: when an order is paid, it goes to the kitchen to be prepared. */
public class KitchenQueue implements OrderListener {

    private final List<Order> pendingOrders = new ArrayList<>();

    @Override
    public void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (newStatus == OrderStatus.PAID) {
            pendingOrders.add(order);
        }
    }

    public void markPrepared(String orderId) {
        boolean removed = pendingOrders.removeIf(order -> order.getId().equals(orderId));
        if (!removed) {
            throw new OrderNotInKitchenException("Order " + orderId + " is not waiting in the kitchen");
        }
    }

    public List<Order> getPendingOrders() {
        return List.copyOf(pendingOrders);
    }
}

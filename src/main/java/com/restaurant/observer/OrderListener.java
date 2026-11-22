package com.restaurant.observer;

import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;

/**
 * Observer pattern: anything that wants to know when an order changes status
 * implements this interface and registers itself on the order.
 * The order does not know who is listening (loose coupling).
 */
public interface OrderListener {

    void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus);
}

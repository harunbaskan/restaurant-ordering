package com.restaurant.observer;

import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer: keeps a message for the customer every time their order changes status.
 * Nothing is printed: messages are stored so tests can check them.
 */
public class CustomerNotifier implements OrderListener {

    private final List<Notification> notifications = new ArrayList<>();

    @Override
    public void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        String message = "Your order " + order.getId() + " is now " + newStatus;
        notifications.add(new Notification(order.getCustomer().getId(), message));
    }

    /** Functional style: filter by customer, then map to the message text. */
    public List<String> getMessagesFor(String customerId) {
        return notifications.stream()
                .filter(n -> n.customerId().equals(customerId))
                .map(Notification::message)
                .toList();
    }
}

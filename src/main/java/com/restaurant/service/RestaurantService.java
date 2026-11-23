package com.restaurant.service;

import com.restaurant.exception.DuplicateOrderException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.model.Menu;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import com.restaurant.observer.OrderListener;
import com.restaurant.payment.Payment;
import com.restaurant.payment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Entry point of the system: connects the menu, the orders and the payments.
 * The menu and the listeners are given from outside (Dependency Injection),
 * so tests can pass their own objects.
 */
public class RestaurantService {

    private final Menu menu;
    private final List<OrderListener> listeners;
    private final Map<String, Order> orders = new LinkedHashMap<>();

    public RestaurantService(Menu menu, List<OrderListener> listeners) {
        this.menu = menu;
        this.listeners = List.copyOf(listeners);
    }

    public List<MenuItem> getMenu() {
        return menu.getItems();
    }

    public Order createOrder(String orderId, Customer customer, LocalDate orderDate) {
        if (orders.containsKey(orderId)) {
            throw new DuplicateOrderException("An order with id " + orderId + " already exists");
        }
        Order order = new Order(orderId, customer, orderDate);
        listeners.forEach(order::addListener);
        orders.put(orderId, order);
        return order;
    }

    public void addItemToOrder(String orderId, String menuItemId, int quantity) {
        findOrder(orderId).addItem(menu.findById(menuItemId), quantity);
    }

    public void removeItemFromOrder(String orderId, String menuItemId) {
        findOrder(orderId).removeItem(menuItemId);
    }

    public BigDecimal getOrderTotal(String orderId) {
        return findOrder(orderId).getTotal();
    }

    public Payment payOrder(String orderId, PaymentMethod method, LocalDate paymentDate) {
        return findOrder(orderId).pay(method, paymentDate);
    }

    public void cancelOrder(String orderId) {
        findOrder(orderId).cancel();
    }

    public Order findOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException("No order with id " + orderId);
        }
        return order;
    }

    /** Functional style: all orders of one customer. */
    public List<Order> getOrdersOf(String customerId) {
        return orders.values().stream()
                .filter(order -> order.getCustomer().getId().equals(customerId))
                .toList();
    }

    /** Functional style: filter paid orders of the day, map to the paid amount, reduce to a sum. */
    public BigDecimal getRevenueOn(LocalDate date) {
        return orders.values().stream()
                .filter(order -> order.getStatus() == OrderStatus.PAID)
                .flatMap(order -> order.getPayment().stream())
                .filter(payment -> payment.paymentDate().equals(date))
                .map(Payment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

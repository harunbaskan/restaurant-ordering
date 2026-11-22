package com.restaurant.observer;

import com.restaurant.model.Customer;
import com.restaurant.model.Food;
import com.restaurant.model.Order;
import com.restaurant.payment.CashPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerNotifierTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 22);

    private CustomerNotifier notifier;

    @BeforeEach
    void setUp() {
        notifier = new CustomerNotifier();
    }

    private Order newOrder(String orderId, String customerId) {
        Order order = new Order(orderId, new Customer(customerId, "Customer " + customerId), TODAY);
        order.addItem(new Food("F1", "Burger", new BigDecimal("250.00")), 1);
        order.addListener(notifier);
        return order;
    }

    @Test
    void customerGetsMessageWhenOrderIsPaid() {
        newOrder("O1", "C1").pay(new CashPayment(new BigDecimal("300.00")), TODAY);
        assertEquals(List.of("Your order O1 is now PAID"), notifier.getMessagesFor("C1"));
    }

    @Test
    void customerGetsMessageWhenOrderIsCancelled() {
        newOrder("O1", "C1").cancel();
        assertEquals(List.of("Your order O1 is now CANCELLED"), notifier.getMessagesFor("C1"));
    }

    @Test
    void customerOnlySeesOwnMessages() {
        newOrder("O1", "C1").cancel();
        newOrder("O2", "C2").cancel();
        assertEquals(List.of("Your order O2 is now CANCELLED"), notifier.getMessagesFor("C2"));
    }

    @Test
    void customerWithNoOrdersHasNoMessages() {
        assertTrue(notifier.getMessagesFor("C9").isEmpty());
    }
}

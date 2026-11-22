package com.restaurant.observer;

import com.restaurant.exception.InsufficientCashException;
import com.restaurant.model.Customer;
import com.restaurant.model.Food;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import com.restaurant.payment.CashPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderListenerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 22);

    private Order order;
    private List<String> events;

    @BeforeEach
    void setUp() {
        order = new Order("O1", new Customer("C1", "Ali"), TODAY);
        order.addItem(new Food("F1", "Burger", new BigDecimal("250.00")), 1);
        events = new ArrayList<>();
    }

    private OrderListener recorder() {
        return (o, oldStatus, newStatus) -> events.add(o.getId() + ":" + oldStatus + "->" + newStatus);
    }

    @Test
    void listenerIsNotifiedWhenOrderIsPaid() {
        order.addListener(recorder());
        order.pay(new CashPayment(new BigDecimal("300.00")), TODAY);
        assertEquals(List.of("O1:OPEN->PAID"), events);
    }

    @Test
    void listenerIsNotifiedWhenOrderIsCancelled() {
        order.addListener(recorder());
        order.cancel();
        assertEquals(List.of("O1:OPEN->CANCELLED"), events);
    }

    @Test
    void allRegisteredListenersAreNotified() {
        order.addListener(recorder());
        order.addListener(recorder());
        order.cancel();
        assertEquals(2, events.size());
    }

    @Test
    void removedListenerIsNotNotified() {
        OrderListener listener = recorder();
        order.addListener(listener);
        order.removeListener(listener);
        order.cancel();
        assertTrue(events.isEmpty());
    }

    @Test
    void listenerIsNotNotifiedWhenPaymentFails() {
        order.addListener(recorder());
        assertThrows(InsufficientCashException.class,
                () -> order.pay(new CashPayment(new BigDecimal("10.00")), TODAY));
        assertTrue(events.isEmpty());
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }
}

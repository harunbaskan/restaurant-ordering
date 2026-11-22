package com.restaurant.observer;

import com.restaurant.exception.OrderNotInKitchenException;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitchenQueueTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 22);

    private KitchenQueue kitchen;
    private Order order;

    @BeforeEach
    void setUp() {
        kitchen = new KitchenQueue();
        order = new Order("O1", new Customer("C1", "Ali"), TODAY);
        order.addItem(new Food("F1", "Burger", new BigDecimal("250.00")), 1);
        order.addListener(kitchen);
    }

    @Test
    void paidOrderIsAddedToKitchenQueue() {
        order.pay(new CashPayment(new BigDecimal("300.00")), TODAY);
        assertEquals(List.of(order), kitchen.getPendingOrders());
    }

    @Test
    void cancelledOrderIsNotSentToKitchen() {
        order.cancel();
        assertTrue(kitchen.getPendingOrders().isEmpty());
    }

    @Test
    void preparedOrderLeavesTheQueue() {
        order.pay(new CashPayment(new BigDecimal("300.00")), TODAY);
        kitchen.markPrepared("O1");
        assertTrue(kitchen.getPendingOrders().isEmpty());
    }

    @Test
    void markingUnknownOrderAsPreparedThrowsOrderNotInKitchenException() {
        assertThrows(OrderNotInKitchenException.class, () -> kitchen.markPrepared("O1"));
    }
}

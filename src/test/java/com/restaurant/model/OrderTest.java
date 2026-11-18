package com.restaurant.model;

import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.ItemNotInOrderException;
import com.restaurant.exception.OrderNotModifiableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderTest {

    private Order order;
    private MenuItem burger;
    private MenuItem ayran;

    @BeforeEach
    void setUp() {
        order = new Order("O1", new Customer("C1", "Ali"), LocalDate.of(2026, 11, 18));
        burger = new Food("F1", "Burger", new BigDecimal("250.00"));
        ayran = new Drink("D1", "Ayran", new BigDecimal("40.00"));
    }

    @Test
    void newOrderIsOpenAndEmpty() {
        assertEquals(OrderStatus.OPEN, order.getStatus());
        assertTrue(order.isEmpty());
    }

    @Test
    void totalOfEmptyOrderIsZero() {
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getTotal()));
    }

    @Test
    void totalIsSumOfPriceTimesQuantity() {
        order.addItem(burger, 2);
        order.addItem(ayran, 1);
        assertEquals(new BigDecimal("540.00"), order.getTotal());
    }

    @Test
    void addingSameItemTwiceIncreasesQuantity() {
        order.addItem(burger, 1);
        order.addItem(burger, 2);
        assertEquals(1, order.getLines().size());
        assertEquals(3, order.getLines().get(0).quantity());
    }

    @Test
    void addingItemWithZeroQuantityThrowsInvalidQuantityException() {
        assertThrows(InvalidQuantityException.class, () -> order.addItem(burger, 0));
    }

    @Test
    void removedItemIsNoLongerInOrder() {
        order.addItem(burger, 1);
        order.addItem(ayran, 1);
        order.removeItem("F1");
        assertEquals(new BigDecimal("40.00"), order.getTotal());
    }

    @Test
    void removingItemNotInOrderThrowsItemNotInOrderException() {
        assertThrows(ItemNotInOrderException.class, () -> order.removeItem("F1"));
    }

    @Test
    void cancelChangesStatusToCancelled() {
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void cancellingCancelledOrderThrowsOrderNotModifiableException() {
        order.cancel();
        assertThrows(OrderNotModifiableException.class, () -> order.cancel());
    }

    @Test
    void addingItemToCancelledOrderThrowsOrderNotModifiableException() {
        order.cancel();
        assertThrows(OrderNotModifiableException.class, () -> order.addItem(burger, 1));
    }

    @Test
    void removingItemFromCancelledOrderThrowsOrderNotModifiableException() {
        order.addItem(burger, 1);
        order.cancel();
        assertThrows(OrderNotModifiableException.class, () -> order.removeItem("F1"));
    }
}

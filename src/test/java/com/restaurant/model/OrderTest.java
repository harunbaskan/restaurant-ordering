package com.restaurant.model;

import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InsufficientCashException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.ItemNotInOrderException;
import com.restaurant.exception.OrderNotModifiableException;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.Payment;
import com.restaurant.payment.PaymentMethod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    @Test
    void payingOrderChangesStatusToPaid() {
        order.addItem(burger, 1);
        order.pay(new CashPayment(new BigDecimal("300.00")), LocalDate.of(2026, 11, 19));
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void orderPassesItsTotalToThePaymentMethod() {
        order.addItem(burger, 2);
        order.addItem(ayran, 1);
        // A fake strategy written as a lambda: Order only depends on the interface.
        PaymentMethod fake = (amount, date) -> new Payment("FAKE", amount, BigDecimal.ZERO, date);
        Payment payment = order.pay(fake, LocalDate.of(2026, 11, 19));
        assertEquals(new BigDecimal("540.00"), payment.amountPaid());
    }

    @Test
    void paidOrderKeepsItsPayment() {
        order.addItem(burger, 1);
        order.pay(new CashPayment(new BigDecimal("300.00")), LocalDate.of(2026, 11, 19));
        assertTrue(order.getPayment().isPresent());
    }

    @Test
    void payingEmptyOrderThrowsEmptyOrderException() {
        assertThrows(EmptyOrderException.class,
                () -> order.pay(new CashPayment(new BigDecimal("100.00")), LocalDate.of(2026, 11, 19)));
    }

    @Test
    void payingPaidOrderAgainThrowsOrderNotModifiableException() {
        order.addItem(burger, 1);
        order.pay(new CashPayment(new BigDecimal("300.00")), LocalDate.of(2026, 11, 19));
        assertThrows(OrderNotModifiableException.class,
                () -> order.pay(new CashPayment(new BigDecimal("300.00")), LocalDate.of(2026, 11, 19)));
    }

    @Test
    void cancellingPaidOrderThrowsOrderNotModifiableException() {
        order.addItem(burger, 1);
        order.pay(new CashPayment(new BigDecimal("300.00")), LocalDate.of(2026, 11, 19));
        assertThrows(OrderNotModifiableException.class, () -> order.cancel());
    }

    @Test
    void failedPaymentKeepsOrderOpen() {
        order.addItem(burger, 1);
        assertThrows(InsufficientCashException.class,
                () -> order.pay(new CashPayment(new BigDecimal("10.00")), LocalDate.of(2026, 11, 19)));
        assertEquals(OrderStatus.OPEN, order.getStatus());
        assertFalse(order.getPayment().isPresent());
    }

    @Test
    void creatingOrderWithEmptyIdThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class,
                () -> new Order("", new Customer("C1", "Ali"), LocalDate.of(2026, 12, 1)));
    }

    @Test
    void creatingOrderWithoutCustomerThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class,
                () -> new Order("O2", null, LocalDate.of(2026, 12, 1)));
    }

    @Test
    void creatingOrderWithoutDateThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class,
                () -> new Order("O2", new Customer("C1", "Ali"), null));
    }
}

package com.restaurant.exception;

import com.restaurant.model.Menu;
import com.restaurant.payment.CashPayment;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExceptionHierarchyTest {

    @Test
    void menuItemNotFoundIsARestaurantException() {
        assertInstanceOf(RestaurantException.class, new MenuItemNotFoundException("F1"));
    }

    @Test
    void menuItemNotFoundMessageContainsTheId() {
        assertEquals("Menu item not found: F1", new MenuItemNotFoundException("F1").getMessage());
    }

    @Test
    void restaurantExceptionIsUnchecked() {
        assertInstanceOf(RuntimeException.class, new RestaurantException("x"));
    }

    @Test
    void domainErrorCanBeCaughtAsRestaurantException() {
        Menu menu = new Menu();
        assertThrows(RestaurantException.class, () -> menu.findById("X99"));
    }

    @Test
    void paymentErrorCanBeCaughtAsPaymentException() {
        CashPayment cash = new CashPayment(new BigDecimal("10.00"));
        assertThrows(PaymentException.class,
                () -> cash.pay(new BigDecimal("50.00"), LocalDate.of(2026, 12, 7)));
    }
}

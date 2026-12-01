package com.restaurant.payment;

import com.restaurant.exception.InsufficientCashException;
import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CashPaymentTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 19);

    @Test
    void payingWithMoreCashReturnsCorrectChange() {
        Payment payment = new CashPayment(new BigDecimal("500.00")).pay(new BigDecimal("340.00"), TODAY);
        assertEquals(new BigDecimal("160.00"), payment.change());
    }

    @Test
    void payingWithExactCashReturnsZeroChange() {
        Payment payment = new CashPayment(new BigDecimal("340.00")).pay(new BigDecimal("340.00"), TODAY);
        assertEquals(0, BigDecimal.ZERO.compareTo(payment.change()));
    }

    @Test
    void payingWithLessCashThrowsInsufficientCashException() {
        CashPayment cash = new CashPayment(new BigDecimal("100.00"));
        assertThrows(InsufficientCashException.class, () -> cash.pay(new BigDecimal("340.00"), TODAY));
    }

    @Test
    void creatingCashPaymentWithZeroCashThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CashPayment(BigDecimal.ZERO));
    }

    @Test
    void creatingCashPaymentWithNegativeCashThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CashPayment(new BigDecimal("-50")));
    }
}

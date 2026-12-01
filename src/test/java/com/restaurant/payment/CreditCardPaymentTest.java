package com.restaurant.payment;

import com.restaurant.exception.CardExpiredException;
import com.restaurant.exception.CardLimitExceededException;
import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreditCardPaymentTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 19);
    private static final LocalDate EXPIRY = LocalDate.of(2027, 1, 31);

    @Test
    void successfulPaymentReducesAvailableLimit() {
        CreditCardPayment card = new CreditCardPayment(EXPIRY, new BigDecimal("1000.00"));
        card.pay(new BigDecimal("340.00"), TODAY);
        assertEquals(new BigDecimal("660.00"), card.getAvailableLimit());
    }

    @Test
    void cardPaymentGivesNoChange() {
        CreditCardPayment card = new CreditCardPayment(EXPIRY, new BigDecimal("1000.00"));
        Payment payment = card.pay(new BigDecimal("340.00"), TODAY);
        assertEquals(BigDecimal.ZERO, payment.change());
    }

    @Test
    void payingOnExpiryDayIsAllowed() {
        CreditCardPayment card = new CreditCardPayment(EXPIRY, new BigDecimal("1000.00"));
        Payment payment = card.pay(new BigDecimal("340.00"), EXPIRY);
        assertEquals(EXPIRY, payment.paymentDate());
    }

    @Test
    void payingAfterExpiryDateThrowsCardExpiredException() {
        CreditCardPayment card = new CreditCardPayment(EXPIRY, new BigDecimal("1000.00"));
        assertThrows(CardExpiredException.class,
                () -> card.pay(new BigDecimal("340.00"), EXPIRY.plusDays(1)));
    }

    @Test
    void payingMoreThanLimitThrowsCardLimitExceededException() {
        CreditCardPayment card = new CreditCardPayment(EXPIRY, new BigDecimal("100.00"));
        assertThrows(CardLimitExceededException.class, () -> card.pay(new BigDecimal("340.00"), TODAY));
    }

    @Test
    void creatingCardWithoutExpiryDateThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new CreditCardPayment(null, new BigDecimal("1000.00")));
    }

    @Test
    void creatingCardWithNegativeLimitThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new CreditCardPayment(EXPIRY, new BigDecimal("-1")));
    }
}

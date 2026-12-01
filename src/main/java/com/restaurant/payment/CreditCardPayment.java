package com.restaurant.payment;

import com.restaurant.exception.CardExpiredException;
import com.restaurant.exception.CardLimitExceededException;
import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Rules: the card must not be expired on the payment date
 * and the amount must not be higher than the available limit.
 * No change is given.
 */
public class CreditCardPayment implements PaymentMethod {

    private final LocalDate expiryDate;
    private BigDecimal availableLimit;

    public CreditCardPayment(LocalDate expiryDate, BigDecimal availableLimit) {
        if (expiryDate == null) {
            throw new InvalidPaymentException("Card must have an expiry date");
        }
        if (availableLimit == null || availableLimit.signum() < 0) {
            throw new InvalidPaymentException("Card limit cannot be negative");
        }
        this.expiryDate = expiryDate;
        this.availableLimit = availableLimit;
    }

    @Override
    public Payment pay(BigDecimal amount, LocalDate paymentDate) {
        if (paymentDate.isAfter(expiryDate)) {
            throw new CardExpiredException("Card expired on " + expiryDate);
        }
        if (amount.compareTo(availableLimit) > 0) {
            throw new CardLimitExceededException(
                    "Amount " + amount + " is higher than the available limit " + availableLimit);
        }
        availableLimit = availableLimit.subtract(amount);
        return new Payment("CREDIT_CARD", amount, BigDecimal.ZERO, paymentDate);
    }

    public BigDecimal getAvailableLimit() {
        return availableLimit;
    }
}

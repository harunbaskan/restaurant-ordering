package com.restaurant.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Strategy pattern: every payment method has its own rules,
 * but the order only knows this interface.
 * New payment methods can be added without changing Order (Open/Closed).
 */
public interface PaymentMethod {

    /**
     * Tries to pay the given amount on the given date.
     * Throws a PaymentException if the rules of this method are not met.
     */
    Payment pay(BigDecimal amount, LocalDate paymentDate);
}

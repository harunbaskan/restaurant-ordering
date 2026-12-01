package com.restaurant.payment;

import com.restaurant.exception.InsufficientCashException;
import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Rule: the customer must give at least the total amount; the rest is returned as change. */
public class CashPayment implements PaymentMethod {

    private final BigDecimal cashGiven;

    public CashPayment(BigDecimal cashGiven) {
        if (cashGiven == null || cashGiven.signum() <= 0) {
            throw new InvalidPaymentException("Cash given must be greater than zero");
        }
        this.cashGiven = cashGiven;
    }

    @Override
    public Payment pay(BigDecimal amount, LocalDate paymentDate) {
        if (cashGiven.compareTo(amount) < 0) {
            throw new InsufficientCashException(
                    "Cash given (" + cashGiven + ") is less than the total (" + amount + ")");
        }
        return new Payment("CASH", amount, cashGiven.subtract(amount), paymentDate);
    }
}

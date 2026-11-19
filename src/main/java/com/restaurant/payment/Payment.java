package com.restaurant.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Result of a successful payment. Immutable. */
public record Payment(String methodName, BigDecimal amountPaid, BigDecimal change, LocalDate paymentDate) {
}

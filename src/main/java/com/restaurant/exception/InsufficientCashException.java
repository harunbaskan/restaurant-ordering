package com.restaurant.exception;

/** Thrown when the cash given is less than the order total. */
public class InsufficientCashException extends PaymentException {

    public InsufficientCashException(String message) {
        super(message);
    }
}

package com.restaurant.exception;

/** Thrown when a payment method is created with invalid data (negative cash, missing expiry date...). */
public class InvalidPaymentException extends PaymentException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}

package com.restaurant.exception;

/** Base exception for all payment problems. */
public class PaymentException extends RestaurantException {

    public PaymentException(String message) {
        super(message);
    }
}

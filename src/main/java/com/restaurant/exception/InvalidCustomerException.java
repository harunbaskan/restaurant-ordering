package com.restaurant.exception;

/** Thrown when a customer is created with invalid data. */
public class InvalidCustomerException extends RestaurantException {

    public InvalidCustomerException(String message) {
        super(message);
    }
}

package com.restaurant.exception;

/** Thrown when an order is created with invalid data (empty id, no customer, no date). */
public class InvalidOrderException extends RestaurantException {

    public InvalidOrderException(String message) {
        super(message);
    }
}

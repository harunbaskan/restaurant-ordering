package com.restaurant.exception;

/** Thrown when an order is created with an id that is already used. */
public class DuplicateOrderException extends RestaurantException {

    public DuplicateOrderException(String message) {
        super(message);
    }
}

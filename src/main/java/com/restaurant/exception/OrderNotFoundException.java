package com.restaurant.exception;

/** Thrown when no order exists with the given id. */
public class OrderNotFoundException extends RestaurantException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}

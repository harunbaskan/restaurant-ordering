package com.restaurant.exception;

/** Thrown when trying to pay an order that has no items. */
public class EmptyOrderException extends RestaurantException {

    public EmptyOrderException(String message) {
        super(message);
    }
}

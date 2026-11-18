package com.restaurant.exception;

/** Thrown when an item is added to an order with a quantity of zero or less. */
public class InvalidQuantityException extends RestaurantException {

    public InvalidQuantityException(String message) {
        super(message);
    }
}

package com.restaurant.exception;

/** Thrown when a paid or cancelled order is changed. */
public class OrderNotModifiableException extends RestaurantException {

    public OrderNotModifiableException(String message) {
        super(message);
    }
}

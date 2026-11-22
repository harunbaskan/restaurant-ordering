package com.restaurant.exception;

/** Thrown when the kitchen tries to finish an order that is not in its queue. */
public class OrderNotInKitchenException extends RestaurantException {

    public OrderNotInKitchenException(String message) {
        super(message);
    }
}

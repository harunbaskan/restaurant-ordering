package com.restaurant.exception;

/** Thrown when trying to remove an item that is not in the order. */
public class ItemNotInOrderException extends RestaurantException {

    public ItemNotInOrderException(String message) {
        super(message);
    }
}

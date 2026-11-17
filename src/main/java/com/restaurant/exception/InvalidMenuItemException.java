package com.restaurant.exception;

/** Thrown when a menu item is created with invalid data (empty name, negative price...). */
public class InvalidMenuItemException extends RestaurantException {

    public InvalidMenuItemException(String message) {
        super(message);
    }
}

package com.restaurant.exception;

/** Thrown when an item with the same id is added to the menu twice. */
public class DuplicateMenuItemException extends RestaurantException {

    public DuplicateMenuItemException(String itemId) {
        super("Menu already contains an item with id: " + itemId);
    }
}

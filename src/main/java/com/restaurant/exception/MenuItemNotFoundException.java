package com.restaurant.exception;

/** Thrown when a menu item with the given id does not exist. */
public class MenuItemNotFoundException extends RestaurantException {

    public MenuItemNotFoundException(String itemId) {
        super("Menu item not found: " + itemId);
    }
}

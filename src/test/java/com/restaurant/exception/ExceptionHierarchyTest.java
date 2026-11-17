package com.restaurant.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ExceptionHierarchyTest {

    @Test
    void menuItemNotFoundIsARestaurantException() {
        assertInstanceOf(RestaurantException.class, new MenuItemNotFoundException("F1"));
    }

    @Test
    void menuItemNotFoundMessageContainsTheId() {
        assertEquals("Menu item not found: F1", new MenuItemNotFoundException("F1").getMessage());
    }

    @Test
    void restaurantExceptionIsUnchecked() {
        assertInstanceOf(RuntimeException.class, new RestaurantException("x"));
    }
}

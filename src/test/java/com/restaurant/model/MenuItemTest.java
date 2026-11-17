package com.restaurant.model;

import com.restaurant.exception.InvalidMenuItemException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MenuItemTest {

    @Test
    void foodHasFoodCategory() {
        MenuItem item = new Food("F1", "Burger", new BigDecimal("250.00"));
        assertEquals(Category.FOOD, item.getCategory());
    }

    @Test
    void drinkHasDrinkCategory() {
        MenuItem item = new Drink("D1", "Ayran", new BigDecimal("40.00"));
        assertEquals(Category.DRINK, item.getCategory());
    }

    @Test
    void dessertHasDessertCategory() {
        MenuItem item = new Dessert("S1", "Baklava", new BigDecimal("120.00"));
        assertEquals(Category.DESSERT, item.getCategory());
    }

    @Test
    void creatingItemWithZeroPriceThrowsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> new Food("F1", "Burger", BigDecimal.ZERO));
    }

    @Test
    void creatingItemWithNegativePriceThrowsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> new Food("F1", "Burger", new BigDecimal("-5")));
    }

    @Test
    void creatingItemWithBlankNameThrowsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> new Drink("D1", "  ", new BigDecimal("40.00")));
    }

    @Test
    void creatingItemWithEmptyIdThrowsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> new Dessert("", "Baklava", new BigDecimal("120.00")));
    }
}

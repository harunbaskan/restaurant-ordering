package com.restaurant.model;

import com.restaurant.exception.DuplicateMenuItemException;
import com.restaurant.exception.MenuItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    private Menu menu;
    private MenuItem burger;
    private MenuItem ayran;
    private MenuItem baklava;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        burger = new Food("F1", "Burger", new BigDecimal("250.00"));
        ayran = new Drink("D1", "Ayran", new BigDecimal("40.00"));
        baklava = new Dessert("S1", "Baklava", new BigDecimal("120.00"));
    }

    @Test
    void newMenuIsEmpty() {
        assertTrue(menu.getItems().isEmpty());
    }

    @Test
    void addedItemAppearsInMenu() {
        menu.addItem(burger);
        assertEquals(List.of(burger), menu.getItems());
    }

    @Test
    void addingItemWithSameIdTwiceThrowsDuplicateMenuItemException() {
        menu.addItem(burger);
        MenuItem sameId = new Food("F1", "Other Burger", new BigDecimal("300.00"));
        assertThrows(DuplicateMenuItemException.class, () -> menu.addItem(sameId));
    }

    @Test
    void findByIdReturnsMatchingItem() {
        menu.addItem(burger);
        assertSame(burger, menu.findById("F1"));
    }

    @Test
    void findByUnknownIdThrowsMenuItemNotFoundException() {
        assertThrows(MenuItemNotFoundException.class, () -> menu.findById("X99"));
    }

    @Test
    void getItemsByCategoryReturnsOnlyThatCategory() {
        menu.addItem(burger);
        menu.addItem(ayran);
        menu.addItem(baklava);
        assertEquals(List.of(ayran), menu.getItemsByCategory(Category.DRINK));
    }

    @Test
    void getItemsByCategoryReturnsEmptyListWhenNoItemMatches() {
        menu.addItem(burger);
        assertTrue(menu.getItemsByCategory(Category.DESSERT).isEmpty());
    }

    @Test
    void returnedMenuListCannotBeModified() {
        menu.addItem(burger);
        assertThrows(UnsupportedOperationException.class, () -> menu.getItems().add(ayran));
    }

    @Test
    void removedItemIsNoLongerInMenu() {
        menu.addItem(burger);
        menu.addItem(ayran);
        menu.removeItem("F1");
        assertEquals(List.of(ayran), menu.getItems());
    }

    @Test
    void removingUnknownItemThrowsMenuItemNotFoundException() {
        assertThrows(MenuItemNotFoundException.class, () -> menu.removeItem("X99"));
    }

    @Test
    void getCheapestInReturnsLowestPricedItemOfCategory() {
        MenuItem water = new Drink("D2", "Water", new BigDecimal("15.00"));
        menu.addItem(ayran);
        menu.addItem(water);
        menu.addItem(burger);
        assertEquals(water, menu.getCheapestIn(Category.DRINK).orElseThrow());
    }

    @Test
    void getCheapestInReturnsEmptyWhenCategoryHasNoItems() {
        menu.addItem(burger);
        assertFalse(menu.getCheapestIn(Category.DESSERT).isPresent());
    }
}

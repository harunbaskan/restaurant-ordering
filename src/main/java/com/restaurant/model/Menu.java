package com.restaurant.model;

import com.restaurant.exception.DuplicateMenuItemException;
import com.restaurant.exception.MenuItemNotFoundException;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Holds the items the restaurant sells. Single responsibility: storing and finding menu items. */
public class Menu {

    private final Map<String, MenuItem> items = new LinkedHashMap<>();

    public void addItem(MenuItem item) {
        if (items.containsKey(item.getId())) {
            throw new DuplicateMenuItemException(item.getId());
        }
        items.put(item.getId(), item);
    }

    public void removeItem(String id) {
        if (items.remove(id) == null) {
            throw new MenuItemNotFoundException(id);
        }
    }

    public MenuItem findById(String id) {
        MenuItem item = items.get(id);
        if (item == null) {
            throw new MenuItemNotFoundException(id);
        }
        return item;
    }

    /** Returns the whole menu. The list cannot be modified from outside. */
    public List<MenuItem> getItems() {
        return Collections.unmodifiableList(List.copyOf(items.values()));
    }

    /** Functional style: the cheapest item of a category, if the category has any item. */
    public Optional<MenuItem> getCheapestIn(Category category) {
        return items.values().stream()
                .filter(item -> item.getCategory() == category)
                .min(Comparator.comparing(MenuItem::getPrice));
    }

    /** Functional style: filter the menu by category. */
    public List<MenuItem> getItemsByCategory(Category category) {
        return items.values().stream()
                .filter(item -> item.getCategory() == category)
                .toList();
    }
}

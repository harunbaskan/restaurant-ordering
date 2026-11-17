package com.restaurant.model;

import com.restaurant.exception.DuplicateMenuItemException;
import com.restaurant.exception.MenuItemNotFoundException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Holds the items the restaurant sells. Single responsibility: storing and finding menu items. */
public class Menu {

    private final Map<String, MenuItem> items = new LinkedHashMap<>();

    public void addItem(MenuItem item) {
        if (items.containsKey(item.getId())) {
            throw new DuplicateMenuItemException(item.getId());
        }
        items.put(item.getId(), item);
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

    /** Functional style: filter the menu by category. */
    public List<MenuItem> getItemsByCategory(Category category) {
        return items.values().stream()
                .filter(item -> item.getCategory() == category)
                .toList();
    }
}

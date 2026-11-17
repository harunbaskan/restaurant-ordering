package com.restaurant.model;

import com.restaurant.exception.InvalidMenuItemException;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Common parent of everything that can be ordered.
 * Subclasses only say which category they belong to (Liskov: any MenuItem
 * can be used wherever a MenuItem is expected).
 */
public abstract class MenuItem {

    private final String id;
    private final String name;
    private final BigDecimal price;

    protected MenuItem(String id, String name, BigDecimal price) {
        if (id == null || id.isBlank()) {
            throw new InvalidMenuItemException("Menu item id cannot be empty");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidMenuItemException("Menu item name cannot be empty");
        }
        if (price == null || price.signum() <= 0) {
            throw new InvalidMenuItemException("Price must be greater than zero for item: " + name);
        }
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public abstract Category getCategory();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuItem other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

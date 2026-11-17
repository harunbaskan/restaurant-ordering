package com.restaurant.model;

import java.math.BigDecimal;

public class Drink extends MenuItem {

    public Drink(String id, String name, BigDecimal price) {
        super(id, name, price);
    }

    @Override
    public Category getCategory() {
        return Category.DRINK;
    }
}

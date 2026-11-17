package com.restaurant.model;

import java.math.BigDecimal;

public class Food extends MenuItem {

    public Food(String id, String name, BigDecimal price) {
        super(id, name, price);
    }

    @Override
    public Category getCategory() {
        return Category.FOOD;
    }
}

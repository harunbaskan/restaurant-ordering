package com.restaurant.model;

import java.math.BigDecimal;

public class Dessert extends MenuItem {

    public Dessert(String id, String name, BigDecimal price) {
        super(id, name, price);
    }

    @Override
    public Category getCategory() {
        return Category.DESSERT;
    }
}

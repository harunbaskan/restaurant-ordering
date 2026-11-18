package com.restaurant.model;

import java.math.BigDecimal;

/** One row of an order: a menu item and how many of it. Immutable. */
public record OrderLine(MenuItem item, int quantity) {

    public BigDecimal getLineTotal() {
        return item.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public OrderLine withExtraQuantity(int extra) {
        return new OrderLine(item, quantity + extra);
    }
}

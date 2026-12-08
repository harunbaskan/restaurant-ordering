package com.restaurant.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderLineTest {

    private final MenuItem burger = new Food("F1", "Burger", new BigDecimal("250.00"));

    @Test
    void lineTotalIsPriceTimesQuantity() {
        OrderLine line = new OrderLine(burger, 3);
        assertEquals(new BigDecimal("750.00"), line.getLineTotal());
    }

    @Test
    void withExtraQuantityReturnsNewLineWithHigherQuantity() {
        OrderLine line = new OrderLine(burger, 1);
        assertEquals(4, line.withExtraQuantity(3).quantity());
    }

    @Test
    void withExtraQuantityDoesNotChangeOriginalLine() {
        OrderLine line = new OrderLine(burger, 1);
        line.withExtraQuantity(3);
        assertEquals(1, line.quantity());
    }
}

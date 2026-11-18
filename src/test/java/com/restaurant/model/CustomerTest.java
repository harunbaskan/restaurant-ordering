package com.restaurant.model;

import com.restaurant.exception.InvalidCustomerException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTest {

    @Test
    void customerKeepsGivenName() {
        Customer customer = new Customer("C1", "Ali");
        assertEquals("Ali", customer.getName());
    }

    @Test
    void creatingCustomerWithBlankNameThrowsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> new Customer("C1", " "));
    }

    @Test
    void creatingCustomerWithEmptyIdThrowsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> new Customer("", "Ali"));
    }
}

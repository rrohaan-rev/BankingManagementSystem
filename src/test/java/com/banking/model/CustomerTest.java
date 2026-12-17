package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// JUnit tests: verify Customer constructors, ID updates, and console formatting.
class CustomerTest {

    // Creates a Customer with three details and asserts the getters return them.
    @Test
    void threeArgumentConstructorStoresCustomerDetails() {
        Customer customer = new Customer("Alice", "alice@example.com", "9876543210");

        assertAll(
                () -> assertEquals("Alice", customer.getCustomerName()),
                () -> assertEquals("alice@example.com", customer.getEmail()),
                () -> assertEquals("9876543210", customer.getPhone())
        );
    }

    // Creates a database-style Customer and asserts the four-argument constructor stores the ID.
    @Test
    void fourArgumentConstructorStoresCustomerId() {
        Customer customer = new Customer(101, "Alice", "alice@example.com", "9876543210");

        assertEquals(101, customer.getCustomerId());
    }

    // Changes the customer ID with its setter and asserts the new value is returned.
    @Test
    void setCustomerIdChangesCustomerId() {
        Customer customer = new Customer("Alice", "alice@example.com", "9876543210");

        customer.setCustomerId(202);

        assertEquals(202, customer.getCustomerId());
    }

    // Creates a Customer and asserts toString includes its name.
    @Test
    void toStringContainsCustomerName() {
        Customer customer = new Customer("Alice", "alice@example.com", "9876543210");

        assertTrue(customer.toString().contains("Alice"));
    }
}
package com.banking.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CustomExceptionTest {

    // InvalidAccountException keeps the message passed to its constructor.
    @Test
    @DisplayName("Invalid account exception stores its message")
    void invalidAccountExceptionStoresMessage() {
        InvalidAccountException exception = new InvalidAccountException("Account was not found");

        assertEquals("Account was not found", exception.getMessage());
    }

    // InsufficientBalanceException keeps the message passed to its constructor.
    @Test
    @DisplayName("Insufficient balance exception stores its message")
    void insufficientBalanceExceptionStoresMessage() {
        InsufficientBalanceException exception = new InsufficientBalanceException("Not enough balance");

        assertEquals("Not enough balance", exception.getMessage());
    }

    // InvalidAccountException extends Exception rather than RuntimeException.
    @Test
    @DisplayName("Invalid account exception is checked")
    void invalidAccountExceptionIsChecked() {
        Object exception = new InvalidAccountException("Account was not found");

        assertTrue(exception instanceof Exception);
        assertFalse(exception instanceof RuntimeException);
    }

    // InsufficientBalanceException extends Exception rather than RuntimeException.
    @Test
    @DisplayName("Insufficient balance exception is checked")
    void insufficientBalanceExceptionIsChecked() {
        Object exception = new InsufficientBalanceException("Not enough balance");

        assertTrue(exception instanceof Exception);
        assertFalse(exception instanceof RuntimeException);
    }
}
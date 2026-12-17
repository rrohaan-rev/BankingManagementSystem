package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TransactionTest {

    // The full constructor stores each transaction field.
    @Test
    @DisplayName("Constructor stores all transaction values")
    void constructorStoresEveryValue() {
        LocalDateTime transactionDate = LocalDateTime.of(2026, 12, 16, 10, 30, 0);
        Transaction transaction = new Transaction(
                42, 1234567890L, "DEPOSIT", 250.50, "TXN-ABC123", transactionDate);

        assertAll(
                () -> assertEquals(42, transaction.getTransactionId()),
                () -> assertEquals(1234567890L, transaction.getAccountNumber()),
                () -> assertEquals("DEPOSIT", transaction.getTransactionType()),
                () -> assertEquals(250.50, transaction.getAmount()),
                () -> assertEquals("TXN-ABC123", transaction.getTransactionReference()),
                () -> assertEquals(transactionDate, transaction.getTransactionDate()));
    }

    // The text form includes the transaction type, amount, and reference.
    @Test
    @DisplayName("String representation contains transaction details")
    void toStringContainsTypeAmountAndReference() {
        Transaction transaction = new Transaction(
                42, 1234567890L, "DEPOSIT", 250.50, "TXN-ABC123",
                LocalDateTime.of(2026, 12, 16, 10, 30, 0));

        String text = transaction.toString();

        assertAll(
                () -> assertTrue(text.contains("DEPOSIT")),
                () -> assertTrue(text.contains("250.5")),
                () -> assertTrue(text.contains("TXN-ABC123")));
    }
}
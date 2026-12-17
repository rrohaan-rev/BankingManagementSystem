package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SavingsAccountTest {

    // A savings account must keep 100.0 as its minimum balance.
    @Test
    @DisplayName("Minimum balance is 100.0")
    void minimumBalanceIsOneHundred() {
        SavingsAccount account = new SavingsAccount(1001L, 1, 1830.0, LocalDate.of(2026, 1, 1));

        assertEquals(100.0, account.getMinimumBalance());
    }

    // The account constructor sets the account type to Savings.
    @Test
    @DisplayName("Account type is Savings")
    void accountTypeIsSavings() {
        SavingsAccount account = new SavingsAccount(1001L, 1, 1830.0, LocalDate.of(2026, 1, 1));

        assertEquals("Savings", account.getAccountType());
    }

    // Savings withdrawals are allowed only when at least 100.0 remains.
    @ParameterizedTest(name = "balance {0}, withdrawal {1} should be allowed: {2}")
    @CsvSource({
            "1830, 1700, true",
            "1830, 1730, true",
            "1830, 1731, false",
            "1830, 1800, false",
            "100, 1, false"
    })
    @DisplayName("Withdrawal respects the savings minimum balance")
    void canWithdrawRespectsMinimumBalance(double balance, double amount, boolean expected) {
        SavingsAccount account = new SavingsAccount(1001L, 1, balance, LocalDate.of(2026, 1, 1));

        if (expected) {
            assertTrue(account.canWithdraw(amount));
        } else {
            assertFalse(account.canWithdraw(amount));
        }
    }
}
package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CurrentAccountTest {

    // A current account has no required minimum balance.
    @Test
    @DisplayName("Minimum balance is 0.0")
    void minimumBalanceIsZero() {
        CurrentAccount account = new CurrentAccount(2001L, 2, 500.0, LocalDate.of(2026, 1, 1));

        assertEquals(0.0, account.getMinimumBalance());
    }

    // The account constructor sets the account type to Current.
    @Test
    @DisplayName("Account type is Current")
    void accountTypeIsCurrent() {
        CurrentAccount account = new CurrentAccount(2001L, 2, 500.0, LocalDate.of(2026, 1, 1));

        assertEquals("Current", account.getAccountType());
    }

    // A current account allows a withdrawal that uses its full balance.
    @Test
    @DisplayName("Can withdraw the full balance")
    void canWithdrawFullBalance() {
        CurrentAccount account = new CurrentAccount(2001L, 2, 500.0, LocalDate.of(2026, 1, 1));

        assertTrue(account.canWithdraw(500.0));
    }

    // A current account does not allow a withdrawal that would make its balance negative.
    @Test
    @DisplayName("Cannot withdraw more than the balance")
    void cannotWithdrawMoreThanBalance() {
        CurrentAccount account = new CurrentAccount(2001L, 2, 500.0, LocalDate.of(2026, 1, 1));

        assertFalse(account.canWithdraw(501.0));
    }
}
package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AccountPolymorphismTest {

    // An Account reference still uses the savings account's minimum-balance rule.
    @Test
    @DisplayName("Savings account minimum balance is available through Account")
    void savingsMinimumBalanceUsesAccountReference() {
        Account account = new SavingsAccount(3001L, 3, 150.0, LocalDate.of(2026, 1, 1));

        assertEquals(100.0, account.getMinimumBalance());
    }

    // An Account reference still uses the current account's minimum-balance rule.
    @Test
    @DisplayName("Current account minimum balance is available through Account")
    void currentMinimumBalanceUsesAccountReference() {
        Account account = new CurrentAccount(3002L, 3, 150.0, LocalDate.of(2026, 1, 1));

        assertEquals(0.0, account.getMinimumBalance());
    }

    // The same withdrawal follows the minimum-balance rule of each account subtype.
    @Test
    @DisplayName("Same withdrawal follows each account type rule")
    void sameWithdrawalDependsOnAccountType() {
        Account savingsAccount = new SavingsAccount(3001L, 3, 150.0, LocalDate.of(2026, 1, 1));
        Account currentAccount = new CurrentAccount(3002L, 3, 150.0, LocalDate.of(2026, 1, 1));

        assertFalse(savingsAccount.canWithdraw(100.0));
        assertTrue(currentAccount.canWithdraw(100.0));
    }
}
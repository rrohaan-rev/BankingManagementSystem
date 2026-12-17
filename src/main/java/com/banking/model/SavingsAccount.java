package com.banking.model;

import java.time.LocalDate;

// Savings account: must always keep at least 100 in the account.
public class SavingsAccount extends Account {

    private static final double MINIMUM_BALANCE = 100.0;

    public SavingsAccount(long accountNumber, int customerId, double balance, LocalDate createdDate) {
        // Send the shared values up to Account's constructor, with the type fixed as "Savings".
        super(accountNumber, customerId, "Savings", balance, createdDate);
    }

    // Savings rule: 100 must stay in the account.
    @Override
    public double getMinimumBalance() {
        return MINIMUM_BALANCE;
    }
}
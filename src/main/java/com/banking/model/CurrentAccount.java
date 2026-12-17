package com.banking.model;

import java.time.LocalDate;

// Current account: no minimum balance, can go down to 0.
public class CurrentAccount extends Account {

    private static final double MINIMUM_BALANCE = 0.0;

    public CurrentAccount(long accountNumber, int customerId, double balance, LocalDate createdDate) {
        // Send the shared values up to Account's constructor, with the type fixed as "Current".
        super(accountNumber, customerId, "Current", balance, createdDate);
    }

    // Current rule: nothing has to stay in the account.
    @Override
    public double getMinimumBalance() {
        return MINIMUM_BALANCE;
    }
}
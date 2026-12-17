package com.banking.model;

import java.time.LocalDate;

// Abstract parent for all account types: holds the shared fields and the withdrawal rule.
// "abstract" means you can't create a plain Account, only a SavingsAccount or CurrentAccount.
public abstract class Account {

    private long accountNumber;
    private int customerId;
    private String accountType;
    private double balance;
    private LocalDate createdDate;

    public Account() { }

    public Account(long accountNumber, int customerId, String accountType,
                   double balance, LocalDate createdDate) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
        this.createdDate = createdDate;
    }

    // Each account type decides how much money must always stay in the account.
    // No body here: SavingsAccount and CurrentAccount each write their own.
    public abstract double getMinimumBalance();

    // Can this amount be taken out without going below this account's minimum?
    public boolean canWithdraw(double amount) {
        double balanceAfter = balance - amount;
        return balanceAfter >= getMinimumBalance();
    }

    public long getAccountNumber() { return accountNumber; }
    public void setAccountNumber(long accountNumber) { this.accountNumber = accountNumber; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }

    @Override
    public String toString() {
        return "Account [Number=" + accountNumber + ", CustomerID=" + customerId
                + ", Type=" + accountType + ", Balance=" + balance
                + ", Created=" + createdDate + "]";
    }
}
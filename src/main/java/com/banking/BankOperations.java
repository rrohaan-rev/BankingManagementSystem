package com.banking;

import java.sql.SQLException;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Customer;
import java.util.List;
import com.banking.model.Transaction;

// Banking service contract: lists operations that the console menu can request.
public interface BankOperations {

    // Creates a customer and returns the new database ID; throws SQLException on failure.
    int createCustomer(Customer customer) throws SQLException;

    // Creates an account for a customer and returns its account number; throws SQLException on failure.
    long createAccount(int customerId, String accountType) throws SQLException;

    // Finds and returns a customer by ID; throws SQLException on database failure.
    Customer getCustomer(int customerId) throws SQLException;

    // Adds an amount to an account; throws InvalidAccountException or SQLException.
    void deposit(long accountNumber, double amount)
            throws InvalidAccountException, SQLException;

    // Removes an amount if allowed; throws account, insufficient-balance, or database errors.
    void withdraw(long accountNumber, double amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException;

    // Returns an account's balance; throws InvalidAccountException or SQLException.
    double checkBalance(long accountNumber) throws InvalidAccountException, SQLException;

    // Moves money between accounts atomically; throws account, balance, or database errors.
    void transfer(long fromAccount, long toAccount, double amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException;

    // Returns transaction history for an account; throws account or database errors.
    List<Transaction> getTransactionHistory(long accountNumber)
            throws InvalidAccountException, SQLException;
}
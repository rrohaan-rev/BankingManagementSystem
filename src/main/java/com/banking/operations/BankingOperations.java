package com.banking.operations;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.AccountNumberGenerator;

// JDBC implementation: performs customer, account, balance, transfer, and history operations.
public class BankingOperations implements BankOperations {

    // Logger for this class: writes messages to app.log (settings in logback.xml).
    private static final Logger logger = LoggerFactory.getLogger(BankingOperations.class);

    // ---------- Option 1: Create Customer ----------
    // Inserts a customer, retrieves its generated ID, and returns it; throws SQLException on database failure.
    @Override
    public int createCustomer(Customer customer) throws SQLException {
        String name = customer.getCustomerName();
        String email = customer.getEmail();
        String phone = customer.getPhone();

        // Name can't be empty
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }

        // Email must have an @ and a .
        if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }

        // Phone must be exactly 10 characters
        if (phone.length() != 10) {
            throw new IllegalArgumentException("Phone number must be 10 digits.");
        }

        // Every character in the phone must be a digit
        for (int i = 0; i < phone.length(); i++) {
            char c = phone.charAt(i);
            if (!Character.isDigit(c)) {
                throw new IllegalArgumentException("Phone number must contain only digits.");
            }
        }
        // Try-with-resources closes the connection automatically after the method finishes.
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)",
                    // Request the database-generated customer ID after the insert.
                    Statement.RETURN_GENERATED_KEYS);
            // ? placeholders keep user values separate from SQL and help prevent SQL injection.
            ps.setString(1, customer.getCustomerName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getPhone());
            ps.executeUpdate();

            // Read the generated key returned by the successful insert.
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int newId = keys.getInt(1);
            customer.setCustomerId(newId);

            // Log the new customer
            logger.info("Customer created: ID " + newId);
            return newId;
        }
    }

    // ---------- Option 2: Create Bank Account ----------
    // Creates a Savings or Current account for an existing customer and returns a unique account number.
    @Override
    public long createAccount(int customerId, String accountType) throws SQLException {
        // Try-with-resources closes the connection automatically after the method finishes.
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement check = conn.prepareStatement(
                    "SELECT customer_id FROM customers WHERE customer_id = ?");
            // ? placeholders prevent SQL injection when inserting the customer ID.
            check.setInt(1, customerId);
            ResultSet rs = check.executeQuery();
            if (!rs.next()) {
                throw new IllegalArgumentException("Customer ID " + customerId + " does not exist.");
            }

            long accountNumber = AccountNumberGenerator.generate();
            // Keep generating until the account-number uniqueness rule is satisfied.
            while (accountExists(conn, accountNumber)) {
                accountNumber = AccountNumberGenerator.generate();
            }

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
                            + "VALUES (?, ?, ?, ?, ?)");
            // ? placeholders keep account values separate from SQL and prevent SQL injection.
            ps.setLong(1, accountNumber);
            ps.setInt(2, customerId);
            ps.setString(3, accountType);
            ps.setDouble(4, 0.0);
            ps.setDate(5, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();

            // Log the new account
            logger.info("Account created: " + accountNumber + " (" + accountType + ") for customer " + customerId);
            return accountNumber;
        }
    }

    // ---------- Option 3: View Customer Details ----------
    // Finds and returns a customer by ID, or throws an IllegalArgumentException if it does not exist.
    @Override
    public Customer getCustomer(int customerId) throws SQLException {
        // Try-with-resources closes the connection automatically after the method finishes.
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM customers WHERE customer_id = ?");
            // ? placeholders prevent SQL injection when filtering by customer ID.
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                throw new IllegalArgumentException("Customer ID " + customerId + " does not exist.");
            }
            return new Customer(rs.getInt("customer_id"), rs.getString("customer_name"),
                    rs.getString("email"), rs.getString("phone"));
        }
    }

    // ---------- Option 4: Deposit ----------
    // Adds a positive amount to an existing account and records a DEPOSIT transaction.
    @Override
    public void deposit(long accountNumber, double amount)
            throws InvalidAccountException, SQLException {
        // Deposits must be greater than zero as a business rule.
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        // Try-with-resources closes the connection automatically after the method finishes.
        try (Connection conn = DBConnection.getConnection()) {
            findBalance(conn, accountNumber);

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE account_number = ?");
            // ? placeholders keep amount and account number out of raw SQL.
            ps.setDouble(1, amount);
            ps.setLong(2, accountNumber);
            ps.executeUpdate();

            recordTransaction(conn, accountNumber, "DEPOSIT", amount, "TXN" + System.currentTimeMillis());

            // Log the deposit
            logger.info("Deposit of " + amount + " into account " + accountNumber);
        }
    }

    // ---------- Option 5: Withdraw ----------
    // Removes a positive amount only if the account can afford it under its own rule
    // (Savings must keep 100, Current can go to 0).
    @Override
    public void withdraw(long accountNumber, double amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException {
        // Withdrawals must be greater than zero as a business rule.
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        // Try-with-resources closes the connection automatically after the method finishes.
        try (Connection conn = DBConnection.getConnection()) {
            // Load the account as a SavingsAccount or CurrentAccount object.
            Account account = findAccount(conn, accountNumber);

            // Ask the account itself if this withdrawal is allowed (polymorphism: each type has its own rule).
            if (!account.canWithdraw(amount)) {
                // Log the blocked withdrawal as a warning
                logger.warn("Withdrawal blocked: account " + accountNumber + " has " + account.getBalance()
                        + ", must keep " + account.getMinimumBalance() + ", requested " + amount);
                throw new InsufficientBalanceException(
                        "Insufficient balance. Available: " + account.getBalance()
                        + ", minimum to keep: " + account.getMinimumBalance() + ", requested: " + amount);
            }

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_number = ?");
            // ? placeholders keep amount and account number out of raw SQL.
            ps.setDouble(1, amount);
            ps.setLong(2, accountNumber);
            ps.executeUpdate();

            recordTransaction(conn, accountNumber, "WITHDRAWAL", amount, "TXN" + System.currentTimeMillis());

            // Log the withdrawal
            logger.info("Withdrawal of " + amount + " from account " + accountNumber);
        }
    }

    // ---------- Option 6: Check Balance ----------
    // Returns the current balance for an existing account or throws InvalidAccountException.
    @Override
    public double checkBalance(long accountNumber) throws InvalidAccountException, SQLException {
        // Try-with-resources closes the connection automatically after the method finishes.
        try (Connection conn = DBConnection.getConnection()) {
            return findBalance(conn, accountNumber);
        }
    }

    // ---------- Option 7: Transfer Money ----------
    // Moves money between two accounts atomically and records both sides of the transfer.
    @Override
    public void transfer(long fromAccount, long toAccount, double amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException {

        // Transfers cannot use the same account for sender and receiver.
        if (fromAccount == toAccount) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }

        // Transfer amounts must be greater than zero as a business rule.
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }

        Connection conn = DBConnection.getConnection();

        try {
            // Disable auto-save so all transfer changes are saved only together.
            conn.setAutoCommit(false);

            // Load the sender as a SavingsAccount or CurrentAccount, and check the receiver exists.
            Account sender = findAccount(conn, fromAccount);
            findBalance(conn, toAccount);

            // Ask the sender's account if it can afford this (Savings must keep 100).
            if (!sender.canWithdraw(amount)) {
                // Log the blocked transfer as a warning
                logger.warn("Transfer blocked: account " + fromAccount + " has " + sender.getBalance()
                        + ", must keep " + sender.getMinimumBalance() + ", requested " + amount);
                throw new InsufficientBalanceException(
                        "Insufficient balance. Available: " + sender.getBalance()
                        + ", minimum to keep: " + sender.getMinimumBalance() + ", requested: " + amount);
            }

            // Remove money from the sender.
            PreparedStatement debit = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_number = ?");
            // ? placeholders keep transfer values separate from SQL.
            debit.setDouble(1, amount);
            debit.setLong(2, fromAccount);
            debit.executeUpdate();

            // Add money to the receiver.
            PreparedStatement credit = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE account_number = ?");
            // ? placeholders keep transfer values separate from SQL.
            credit.setDouble(1, amount);
            credit.setLong(2, toAccount);
            credit.executeUpdate();

            // Record both transfer entries using one shared reference.
            String reference = "TRF" + System.currentTimeMillis();
            recordTransaction(conn, fromAccount, "TRANSFER_OUT", amount, reference);
            recordTransaction(conn, toAccount, "TRANSFER_IN", amount, reference);

            // Commit only after both balances and both records succeed.
            conn.commit();

            // Log the successful transfer
            logger.info("Transfer of " + amount + " from " + fromAccount + " to " + toAccount + " (ref " + reference + ")");

        } catch (InvalidAccountException | InsufficientBalanceException | SQLException e) {
            // Log the failure before undoing everything
            logger.error("Transfer failed, rolling back: " + e.getMessage());
            // Undo every transfer change if any database or validation step fails.
            conn.rollback();
            throw e;

        } finally {
            // Always close the connection, including after success or rollback.
            conn.close();
        }
    }

    // ---------- Option 8: Transaction History ----------
    // Returns the existing account's transactions from oldest to newest.
    @Override
    public List<Transaction> getTransactionHistory(long accountNumber)
            throws InvalidAccountException, SQLException {

        // Try-with-resources closes the connection automatically after the method finishes.
        try (Connection conn = DBConnection.getConnection()) {
            // Account-history lookup must reject an account that does not exist.
            findBalance(conn, accountNumber);

            // Get all transactions for this account, oldest first.
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date");
            // ? placeholders prevent SQL injection when filtering by account number.
            ps.setLong(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            // Start with an empty list for the account's history.
            List<Transaction> history = new ArrayList<>();

            // Convert each database row into a Transaction object.
            while (rs.next()) {
                int transactionId = rs.getInt("transaction_id");
                long accNumber = rs.getLong("account_number");
                String type = rs.getString("transaction_type");
                double amount = rs.getDouble("amount");
                String reference = rs.getString("transaction_reference");

                Timestamp timestamp = rs.getTimestamp("transaction_date");
                LocalDateTime date = timestamp.toLocalDateTime();

                Transaction t = new Transaction(transactionId, accNumber, type, amount, reference, date);
                history.add(t);
            }
            return history;
        }
    }

    // ---------- Helper methods (used by the options above) ----------

    // Finds and returns a balance, or throws InvalidAccountException if the account does not exist.
    private double findBalance(Connection conn, long accountNumber)
            throws InvalidAccountException, SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "SELECT balance FROM accounts WHERE account_number = ?");
        // ? placeholders prevent SQL injection when finding the account.
        ps.setLong(1, accountNumber);
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
        }
        return rs.getDouble("balance");
    }

    // Loads one account row and turns it into a SavingsAccount or CurrentAccount object,
    // or throws InvalidAccountException if the account does not exist.
    private Account findAccount(Connection conn, long accountNumber)
            throws InvalidAccountException, SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM accounts WHERE account_number = ?");
        // ? placeholders prevent SQL injection when finding the account.
        ps.setLong(1, accountNumber);
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
        }

        int customerId = rs.getInt("customer_id");
        String accountType = rs.getString("account_type");
        double balance = rs.getDouble("balance");
        LocalDate createdDate = rs.getDate("created_date").toLocalDate();

        // Build the right kind of account based on the type stored in MySQL.
        if (accountType.equals("Savings")) {
            return new SavingsAccount(accountNumber, customerId, balance, createdDate);
        } else {
            return new CurrentAccount(accountNumber, customerId, balance, createdDate);
        }
    }

    // Checks whether an account number already exists and returns true if it is taken.
    private boolean accountExists(Connection conn, long accountNumber) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "SELECT account_number FROM accounts WHERE account_number = ?");
        // ? placeholders prevent SQL injection while checking account uniqueness.
        ps.setLong(1, accountNumber);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }

    // Inserts one transaction row and returns nothing; throws SQLException on database failure.
    private void recordTransaction(Connection conn, long accountNumber, String type,
                                   double amount, String reference) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO transactions (account_number, transaction_type, amount, "
                        + "transaction_reference, transaction_date) VALUES (?, ?, ?, ?, ?)");
        // ? placeholders keep all transaction fields separate from SQL.
        ps.setLong(1, accountNumber);
        ps.setString(2, type);
        ps.setDouble(3, amount);
        ps.setString(4, reference);
        ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
        ps.executeUpdate();
    }

}
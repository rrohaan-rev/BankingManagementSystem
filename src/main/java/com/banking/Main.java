package com.banking;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

// Main menu: reads menu choices and calls BankingOperations for banking actions.
public class Main {

    // Starts the app, repeats the menu, and handles known errors for the user.
    public static void main(String[] args) {
        BankOperations bank = new BankingOperations();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = InputUtility.readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        createCustomer(bank);
                        break;
                    case 2:
                        createAccount(bank);
                        break;
                    case 3:
                        viewCustomer(bank);
                        break;
                    case 4:
                        deposit(bank);
                        break;
                    case 5:
                        withdraw(bank);
                        break;
                    case 6:
                        checkBalance(bank);
                        break;
                    case 7:
                        transfer(bank);
                        break;
                    case 8:
                        viewHistory(bank);
                        break;
                    case 9:
                        running = false;
                        System.out.println("Thank you for banking with us. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter a number from 1 to 9.");
                }
            } catch (InvalidAccountException | InsufficientBalanceException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLIntegrityConstraintViolationException e) {
                // The database blocks duplicate emails as a business-rule violation.
                System.out.println("Error: That email is already registered.");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    // Prints the available menu choices; takes no input and returns no value.
    private static void printMenu() {
        System.out.println();
        System.out.println("====================================");
        System.out.println("       BANKING MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println("1. Create Customer");
        System.out.println("2. Create Bank Account");
        System.out.println("3. View Customer Details");
        System.out.println("4. Deposit Money");
        System.out.println("5. Withdraw Money");
        System.out.println("6. Check Account Balance");
        System.out.println("7. Transfer Money");
        System.out.println("8. View Transaction History");
        System.out.println("9. Exit");
    }

    // Reads new customer details and creates the customer; returns nothing or throws SQLException.
    private static void createCustomer(BankOperations bank) throws SQLException {
        String name = InputUtility.readString("Enter name: ");
        String email = InputUtility.readString("Enter email: ");
        String phone = InputUtility.readString("Enter phone: ");
        int id = bank.createCustomer(new Customer(name, email, phone));
        System.out.println("Customer created. Customer ID: " + id);
    }

    // Reads a customer ID and account type, then creates an account; throws SQLException on database failure.
    private static void createAccount(BankOperations bank) throws SQLException {
        int customerId = InputUtility.readInt("Enter customer ID: ");
        int type = InputUtility.readInt("Account type (1 = Savings, 2 = Current): ");
        String accountType;
        if (type == 1) {
            accountType = "Savings";
        } else if (type == 2) {
            accountType = "Current";
        } else {
            // Only Savings and Current are valid account types.
            throw new IllegalArgumentException("Account type must be 1 or 2.");
        }
        long accountNumber = bank.createAccount(customerId, accountType);
        System.out.println(accountType + " account created. Account number: " + accountNumber);
    }

    // Reads a customer ID and prints its details; throws SQLException on database failure.
    private static void viewCustomer(BankOperations bank) throws SQLException {
        int customerId = InputUtility.readInt("Enter customer ID: ");
        Customer customer = bank.getCustomer(customerId);
        System.out.println(customer);
    }

    // Reads an account and positive amount, then adds the deposit; throws invalid-account or database errors.
    private static void deposit(BankOperations bank) throws InvalidAccountException, SQLException {
        long accountNumber = InputUtility.readLong("Enter account number: ");
        double amount = InputUtility.readDouble("Enter deposit amount: ");
        bank.deposit(accountNumber, amount);
        System.out.println("Deposited " + amount + ". New balance: " + bank.checkBalance(accountNumber));
    }

    // Reads an account and amount, then withdraws if allowed; throws account, balance, or database errors.
    private static void withdraw(BankOperations bank)
            throws InvalidAccountException, InsufficientBalanceException, SQLException {
        long accountNumber = InputUtility.readLong("Enter account number: ");
        double amount = InputUtility.readDouble("Enter withdrawal amount: ");
        bank.withdraw(accountNumber, amount);
        System.out.println("Withdrew " + amount + ". New balance: " + bank.checkBalance(accountNumber));
    }

    // Reads an account number and prints its current balance; throws account or database errors.
    private static void checkBalance(BankOperations bank) throws InvalidAccountException, SQLException {
        long accountNumber = InputUtility.readLong("Enter account number: ");
        System.out.println("Current balance: " + bank.checkBalance(accountNumber));
    }

    // Reads sender, receiver, and amount, then performs a transfer; throws account, balance, or database errors.
    private static void transfer(BankOperations bank)
            throws InvalidAccountException, InsufficientBalanceException, SQLException {
        long fromAccount = InputUtility.readLong("Enter sender account number: ");
        long toAccount = InputUtility.readLong("Enter receiver account number: ");
        double amount = InputUtility.readDouble("Enter transfer amount: ");

        bank.transfer(fromAccount, toAccount, amount);
        System.out.println("Transferred " + amount + " successfully.");
        System.out.println("Sender balance: " + bank.checkBalance(fromAccount));
        System.out.println("Receiver balance: " + bank.checkBalance(toAccount));
    }

    // Reads an account and prints each transaction plus deposit and withdrawal totals; throws account or database errors.
    private static void viewHistory(BankOperations bank)
            throws InvalidAccountException, SQLException {

        long accountNumber = InputUtility.readLong("Enter account number: ");

        List<Transaction> history = bank.getTransactionHistory(accountNumber);

        if (history.isEmpty()) {
            System.out.println("No transactions found for this account.");
        } else {
            System.out.println("Date | Type | Amount | Reference");
            for (Transaction t : history) {
                System.out.println(t);
            }

            // ----- Summary using Java 8 Streams -----
            double totalDeposits = history.stream()
                    // Keep only deposit transactions.
                    .filter(t -> t.getTransactionType().equals("DEPOSIT"))
                    // Convert the matching amounts to doubles.
                    .mapToDouble(t -> t.getAmount())
                    // Add all deposit amounts together.
                    .sum();

            double totalWithdrawals = history.stream()
                    // Keep only withdrawal transactions.
                    .filter(t -> t.getTransactionType().equals("WITHDRAWAL"))
                    // Convert the matching amounts to doubles.
                    .mapToDouble(t -> t.getAmount())
                    // Add all withdrawal amounts together.
                    .sum();

            System.out.println("------------------------------");
            System.out.println("Total deposits: " + totalDeposits);
            System.out.println("Total withdrawals: " + totalWithdrawals);
            System.out.println("Number of transactions: " + history.size());
        }
    }
}
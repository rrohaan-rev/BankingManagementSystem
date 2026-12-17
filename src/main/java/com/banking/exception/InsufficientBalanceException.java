package com.banking.exception;

// Banking exception: raised when a withdrawal or transfer exceeds the available balance.
public class InsufficientBalanceException extends Exception {

    // Creates the exception with a beginner-readable error message.
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
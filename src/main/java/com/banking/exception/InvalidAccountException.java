package com.banking.exception;

// Banking exception: raised when an account number cannot be found.
public class InvalidAccountException extends Exception {

    // Creates the exception with a beginner-readable error message.
    public InvalidAccountException(String message) {
        super(message);
    }
}
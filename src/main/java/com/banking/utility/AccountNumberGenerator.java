package com.banking.utility;

// Account-number utility: creates random 10-digit account numbers for new accounts.
public class AccountNumberGenerator {

    // Generates and returns a random number from 1000000000 to 9999999999.
    public static long generate() {
        return 1000000000L + (long) (Math.random() * 9000000000L);
    }
}
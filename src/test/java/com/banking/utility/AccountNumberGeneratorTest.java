package com.banking.utility;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// JUnit tests: verify that account numbers are 10 digits and vary between calls.
class AccountNumberGeneratorTest {

    // Runs 100 generations and asserts each number is inside the 10-digit range.
    @Test
    void generatedNumberIsAlwaysTenDigits() {
        for (int run = 0; run < 100; run++) {
            long accountNumber = AccountNumberGenerator.generate();

            assertTrue(accountNumber >= 1000000000L
                    && accountNumber <= 9999999999L);
        }
    }

    // Generates two numbers and asserts they are usually different.
    @Test
    void twoGeneratedNumbersAreUsuallyDifferent() {
        long firstNumber = AccountNumberGenerator.generate();
        long secondNumber = AccountNumberGenerator.generate();

        assertNotEquals(firstNumber, secondNumber);
    }
}
package com.banking.utility;

import java.util.Scanner;

// Console input helper: reads typed values and repeats prompts for invalid input.
public class InputUtility {

    private static final Scanner sc = new Scanner(System.in);

    // Reads and trims a line of text after showing the prompt; returns the entered text.
    public static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    // Reads a whole number, asking again until the input is valid; returns the integer.
    public static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // Reads an account-number-sized long value, asking again until valid; returns the long.
    public static long readLong(String prompt) {
        while (true) {
            try {
                return Long.parseLong(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Reads a decimal amount, asking again until valid; returns the double.
    public static double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}
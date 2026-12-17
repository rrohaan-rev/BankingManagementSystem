package com.banking.model;

// Customer model: stores customer ID and contact details used by the console and database.
public class Customer {

    private int customerId;
    private String customerName;
    private String email;
    private String phone;

    // Creates an empty customer that can be filled with setters.
    public Customer() { }

    // Creates a new customer without an ID; the database assigns the ID later.
    public Customer(String customerName, String email, String phone) {
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
    }

    // Creates a customer loaded from the database, including its existing ID.
    public Customer(int customerId, String customerName, String email, String phone) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    // Formats this customer for readable console output; takes no input and returns a String.
    @Override
    public String toString() {
        return "Customer [ID=" + customerId + ", Name=" + customerName
                + ", Email=" + email + ", Phone=" + phone + "]";
    }
}
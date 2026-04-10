package com.tourbooking.model;

/**
 * Customer — Extends User (OOP: Inheritance)
 * -----------------------------------------------
 * Represents a registered tourist/customer.
 * Inherits userId, name, email, password, role from User.
 * Adds phone and address specific to customers.
 */
public class Customer extends User {

    /** 10-digit phone number */
    private String phone;

    /** Home or contact address */
    private String address;

    // ----------------------------------------------------------------
    // Default constructor — sets role automatically
    // ----------------------------------------------------------------
    public Customer() {
        this.role = "CUSTOMER";
    }

    // ----------------------------------------------------------------
    // Full constructor used when creating a new customer
    // ----------------------------------------------------------------
    public Customer(int userId, String name, String email, String password,
                    String phone, String address) {
        super(userId, name, email, password, "CUSTOMER");
        this.phone   = phone;
        this.address = address;
    }

    // ----------------------------------------------------------------
    // Polymorphism: overrides abstract method from User
    // Returns the title shown on the customer dashboard header
    // ----------------------------------------------------------------
    @Override
    public String getDashboardTitle() {
        return "Customer Dashboard — Welcome, " + name;
    }

    // ----------------------------------------------------------------
    // Getters and Setters — Encapsulation
    // ----------------------------------------------------------------

    public String getPhone()                 { return phone; }
    public void   setPhone(String phone)     { this.phone = phone; }

    public String getAddress()               { return address; }
    public void   setAddress(String address) { this.address = address; }
}

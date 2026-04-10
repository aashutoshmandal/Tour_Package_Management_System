package com.tourbooking.model;

/**
 * Admin — Extends User (OOP: Inheritance)
 * -----------------------------------------------
 * Represents a system administrator.
 * Has access to package management, booking reports,
 * and customer records.
 */
public class Admin extends User {

    // ----------------------------------------------------------------
    // Default constructor — sets role automatically
    // ----------------------------------------------------------------
    public Admin() {
        this.role = "ADMIN";
    }

    // ----------------------------------------------------------------
    // Full constructor
    // ----------------------------------------------------------------
    public Admin(int userId, String name, String email, String password) {
        super(userId, name, email, password, "ADMIN");
    }

    // ----------------------------------------------------------------
    // Polymorphism: overrides abstract method from User
    // Returns the title shown on the admin dashboard header
    // ----------------------------------------------------------------
    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard — " + name;
    }
}

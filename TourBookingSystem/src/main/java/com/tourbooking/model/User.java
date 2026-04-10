package com.tourbooking.model;

/**
 * User — Abstract Base Class (OOP: Abstraction + Inheritance)
 * -----------------------------------------------
 * Holds attributes common to both Customer and Admin.
 * Cannot be instantiated directly — must be subclassed.
 *
 * OOP concepts used:
 *   - Abstraction   : abstract class, abstract method getDashboardTitle()
 *   - Encapsulation : all fields are private/protected with getters & setters
 *   - Inheritance   : Customer and Admin both extend this class
 */
public abstract class User {

    /** Unique database ID for this user */
    protected int userId;

    /** Full name of the user */
    protected String name;

    /** Email address (used as login username) */
    protected String email;

    /** Password (plain text for academic purposes) */
    protected String password;

    /** Role: either "CUSTOMER" or "ADMIN" */
    protected String role;

    // ----------------------------------------------------------------
    // Default constructor (required for DAO mapping)
    // ----------------------------------------------------------------
    public User() {}

    // ----------------------------------------------------------------
    // Full constructor
    // ----------------------------------------------------------------
    public User(int userId, String name, String email, String password, String role) {
        this.userId   = userId;
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.role     = role;
    }

    // ----------------------------------------------------------------
    // Abstract method — Polymorphism
    // Each subclass returns its own dashboard title
    // ----------------------------------------------------------------
    public abstract String getDashboardTitle();

    // ----------------------------------------------------------------
    // Getters and Setters — Encapsulation
    // ----------------------------------------------------------------

    public int    getUserId()            { return userId; }
    public void   setUserId(int userId)  { this.userId = userId; }

    public String getName()              { return name; }
    public void   setName(String name)   { this.name = name; }

    public String getEmail()             { return email; }
    public void   setEmail(String email) { this.email = email; }

    public String getPassword()                  { return password; }
    public void   setPassword(String password)   { this.password = password; }

    public String getRole()              { return role; }
    public void   setRole(String role)   { this.role = role; }

    @Override
    public String toString() {
        return "User{id=" + userId + ", name='" + name + "', role='" + role + "'}";
    }
}

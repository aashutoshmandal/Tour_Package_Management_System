package com.tourbooking.dao;

import com.tourbooking.database.DatabaseConnection;
import com.tourbooking.model.Admin;
import com.tourbooking.model.Customer;
import com.tourbooking.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UserDAO — Data Access Object Pattern
 * -----------------------------------------------
 * Handles all database operations for the users table.
 * Separates SQL logic from business/UI logic (DAO pattern).
 *
 * Methods:
 *   - login()             : authenticate user, return Customer or Admin
 *   - registerCustomer()  : insert new customer row
 *   - emailExists()       : check for duplicate emails
 *   - getAllCustomers()    : fetch all customers (ArrayList)
 *   - getCustomerMap()    : fast ID-based lookup (HashMap)
 */
public class UserDAO {

    /** Convenience method: get the shared MySQL connection */
    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ----------------------------------------------------------------
    // login() — Authenticate a user by email + password
    // Returns a Customer or Admin object, or null if not found
    // Demonstrates Polymorphism: returns different subtype based on role
    // ----------------------------------------------------------------
    public User login(String email, String password) {
        // Use PreparedStatement to prevent SQL injection
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, email.trim());
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String role = rs.getString("role");
                // Polymorphism: return the correct subtype based on role
                if ("ADMIN".equals(role)) {
                    return new Admin(
                        rs.getInt("userId"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password")
                    );
                } else {
                    return new Customer(
                        rs.getInt("userId"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("phone"),
                        rs.getString("address")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Login error: " + e.getMessage());
        }
        return null; // null means login failed
    }

    // ----------------------------------------------------------------
    // registerCustomer() — Insert a new customer into the database
    // Returns true on success, false on failure (e.g. duplicate email)
    // ----------------------------------------------------------------
    public boolean registerCustomer(Customer customer) {
        String sql = "INSERT INTO users (name, email, password, role, phone, address) " +
                     "VALUES (?, ?, ?, 'CUSTOMER', ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getEmail().trim().toLowerCase());
            ps.setString(3, customer.getPassword());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getAddress());
            return ps.executeUpdate() > 0; // returns 1 if inserted
        } catch (SQLException e) {
            System.err.println("[UserDAO] Register error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // emailExists() — Check if an email is already registered
    // Used during registration to prevent duplicates
    // ----------------------------------------------------------------
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] EmailExists error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // getAllCustomers() — Fetch all customer accounts
    // Uses ArrayList (Data Structure) to store results
    // Used by Admin to view customer list
    // ----------------------------------------------------------------
    public List<Customer> getAllCustomers() {
        // ArrayList: ordered list, allows duplicates, O(1) random access
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'CUSTOMER' ORDER BY name";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                customers.add(new Customer(
                    rs.getInt("userId"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("phone"),
                    rs.getString("address")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] GetAllCustomers error: " + e.getMessage());
        }
        return customers;
    }

    // ----------------------------------------------------------------
    // getCustomerMap() — Fast lookup of customers by ID
    // Uses HashMap (Data Structure) for O(1) access by key
    // ----------------------------------------------------------------
    public Map<Integer, Customer> getCustomerMap() {
        // HashMap: key=userId, value=Customer object, O(1) lookup
        Map<Integer, Customer> map = new HashMap<>();
        for (Customer c : getAllCustomers()) {
            map.put(c.getUserId(), c);
        }
        return map;
    }
}

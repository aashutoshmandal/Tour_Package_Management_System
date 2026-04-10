package com.tourbooking.dao;

import com.tourbooking.database.DatabaseConnection;
import com.tourbooking.model.TourPackage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TourPackageDAO — Data Access Object Pattern
 * -----------------------------------------------
 * Handles all database operations for the tour_packages table.
 * Admin uses this DAO to add, edit, and delete packages.
 * Customers use it to browse available packages.
 *
 * Methods:
 *   - getAllPackages()        : all packages (admin view)
 *   - getAvailablePackages() : only AVAILABLE packages (customer view)
 *   - getPackageById()       : single package by ID
 *   - addPackage()           : insert new package (admin)
 *   - updatePackage()        : update existing package (admin)
 *   - deletePackage()        : delete a package (admin)
 *   - incrementBookingCount(): called when a booking is made
 *   - decrementBookingCount(): called when a booking is cancelled
 */
public class TourPackageDAO {

    /** Convenience method: get the shared MySQL connection */
    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ----------------------------------------------------------------
    // getAllPackages() — Returns ALL packages (for admin management)
    // Uses ArrayList (ordered list) as data structure
    // ----------------------------------------------------------------
    public List<TourPackage> getAllPackages() {
        return runQuery("SELECT * FROM tour_packages ORDER BY title");
    }

    // ----------------------------------------------------------------
    // getAvailablePackages() — Returns only bookable packages
    // Filtered by availabilityStatus = 'AVAILABLE'
    // ----------------------------------------------------------------
    public List<TourPackage> getAvailablePackages() {
        return runQuery(
            "SELECT * FROM tour_packages WHERE availabilityStatus = 'AVAILABLE' ORDER BY title"
        );
    }

    // ----------------------------------------------------------------
    // Helper: runs a SELECT query and maps results to a List
    // ----------------------------------------------------------------
    private List<TourPackage> runQuery(String sql) {
        List<TourPackage> packages = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                packages.add(mapRow(rs)); // convert each row to a TourPackage object
            }
        } catch (SQLException e) {
            System.err.println("[PackageDAO] Query error: " + e.getMessage());
        }
        return packages;
    }

    // ----------------------------------------------------------------
    // getPackageById() — Fetch one package by its primary key
    // ----------------------------------------------------------------
    public TourPackage getPackageById(int id) {
        String sql = "SELECT * FROM tour_packages WHERE packageId = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[PackageDAO] GetById error: " + e.getMessage());
        }
        return null;
    }

    // ----------------------------------------------------------------
    // addPackage() — INSERT a new tour package (admin only)
    // Returns true on success
    // ----------------------------------------------------------------
    public boolean addPackage(TourPackage p) {
        String sql = "INSERT INTO tour_packages " +
                     "(title, destination, duration, price, availabilityStatus, " +
                     " description, hotel, transportation, maxCapacity, currentBookings) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, p.getTitle());
            ps.setString(2, p.getDestination());
            ps.setInt(3, p.getDuration());
            ps.setDouble(4, p.getPrice());
            ps.setString(5, p.getAvailabilityStatus());
            ps.setString(6, p.getDescription());
            ps.setString(7, p.getHotel());
            ps.setString(8, p.getTransportation());
            ps.setInt(9, p.getMaxCapacity());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PackageDAO] Add error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // updatePackage() — UPDATE an existing package (admin only)
    // ----------------------------------------------------------------
    public boolean updatePackage(TourPackage p) {
        String sql = "UPDATE tour_packages SET " +
                     "title=?, destination=?, duration=?, price=?, " +
                     "availabilityStatus=?, description=?, hotel=?, " +
                     "transportation=?, maxCapacity=? " +
                     "WHERE packageId=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, p.getTitle());
            ps.setString(2, p.getDestination());
            ps.setInt(3, p.getDuration());
            ps.setDouble(4, p.getPrice());
            ps.setString(5, p.getAvailabilityStatus());
            ps.setString(6, p.getDescription());
            ps.setString(7, p.getHotel());
            ps.setString(8, p.getTransportation());
            ps.setInt(9, p.getMaxCapacity());
            ps.setInt(10, p.getPackageId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PackageDAO] Update error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // deletePackage() — DELETE a package row by ID (admin only)
    // ----------------------------------------------------------------
    public boolean deletePackage(int id) {
        String sql = "DELETE FROM tour_packages WHERE packageId = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PackageDAO] Delete error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // incrementBookingCount() — Called when a booking is CONFIRMED
    // Also sets status to FULL if capacity is reached
    // ----------------------------------------------------------------
    public boolean incrementBookingCount(int id) {
        try {
            // Increment the booking counter
            PreparedStatement ps1 = conn().prepareStatement(
                "UPDATE tour_packages SET currentBookings = currentBookings + 1 WHERE packageId = ?");
            ps1.setInt(1, id);
            ps1.executeUpdate();

            // Auto-mark as FULL if bookings have reached max capacity
            PreparedStatement ps2 = conn().prepareStatement(
                "UPDATE tour_packages SET availabilityStatus = 'FULL' " +
                "WHERE packageId = ? AND currentBookings >= maxCapacity");
            ps2.setInt(1, id);
            ps2.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[PackageDAO] Increment error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // decrementBookingCount() — Called when a booking is CANCELLED
    // Resets status back to AVAILABLE
    // ----------------------------------------------------------------
    public boolean decrementBookingCount(int id) {
        String sql = "UPDATE tour_packages " +
                     "SET currentBookings = GREATEST(0, currentBookings - 1), " +
                     "    availabilityStatus = 'AVAILABLE' " +
                     "WHERE packageId = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PackageDAO] Decrement error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // mapRow() — Converts a ResultSet row into a TourPackage object
    // Called every time we read a row from the database
    // ----------------------------------------------------------------
    private TourPackage mapRow(ResultSet rs) throws SQLException {
        return new TourPackage(
            rs.getInt("packageId"),
            rs.getString("title"),
            rs.getString("destination"),
            rs.getInt("duration"),
            rs.getDouble("price"),
            rs.getString("availabilityStatus"),
            rs.getString("description"),
            rs.getString("hotel"),
            rs.getString("transportation"),
            rs.getInt("maxCapacity"),
            rs.getInt("currentBookings")
        );
    }
}

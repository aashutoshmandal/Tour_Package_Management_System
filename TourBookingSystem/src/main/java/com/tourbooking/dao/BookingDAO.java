package com.tourbooking.dao;

import com.tourbooking.database.DatabaseConnection;
import com.tourbooking.model.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * BookingDAO — Data Access Object Pattern
 * -----------------------------------------------
 * Handles all database operations for the bookings table.
 *
 * Data structures used (from design document):
 *   - LinkedList  : for customer booking history (efficient insertion)
 *   - ArrayList   : for admin full bookings report
 *
 * Methods:
 *   - createBooking()          : insert a new booking
 *   - cancelBooking()          : set status to CANCELLED
 *   - getBookingsByCustomer()  : all bookings for one customer (LinkedList)
 *   - getAllBookings()          : all bookings in system (ArrayList)
 *   - getTotalRevenue()        : sum of all confirmed booking amounts
 *   - getTotalBookingCount()   : count of confirmed bookings
 */
public class BookingDAO {

    /** Convenience method: get the shared MySQL connection */
    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ----------------------------------------------------------------
    // createBooking() — INSERT a new booking into the database
    // Returns true if the row was inserted successfully
    // ----------------------------------------------------------------
    public boolean createBooking(Booking booking) {
        String sql = "INSERT INTO bookings " +
                     "(customerId, packageId, bookingDate, numberOfPersons, totalAmount, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, booking.getCustomerId());
            ps.setInt(2, booking.getPackageId());
            ps.setString(3, booking.getBookingDate());  // "yyyy-MM-dd" string maps to DATE
            ps.setInt(4, booking.getNumberOfPersons());
            ps.setDouble(5, booking.getTotalAmount());
            ps.setString(6, booking.getStatus());       // "CONFIRMED"
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Create error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // cancelBooking() — UPDATE booking status to CANCELLED
    // Called when a customer cancels from their dashboard
    // ----------------------------------------------------------------
    public boolean cancelBooking(int bookingId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE bookingId = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Cancel error: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------
    // getBookingsByCustomer() — All bookings for a specific customer
    // Uses LinkedList (Data Structure) — efficient front/back insertion
    // JOIN with users and tour_packages to get display names
    // ----------------------------------------------------------------
    public LinkedList<Booking> getBookingsByCustomer(int customerId) {
        // LinkedList: good for sequential traversal and history display
        LinkedList<Booking> bookings = new LinkedList<>();
        String sql =
            "SELECT b.*, u.name AS customerName, " +
            "       t.title AS packageTitle, t.destination, t.price AS packagePrice " +
            "FROM bookings b " +
            "JOIN users u         ON b.customerId = u.userId " +
            "JOIN tour_packages t ON b.packageId  = t.packageId " +
            "WHERE b.customerId = ? " +
            "ORDER BY b.bookingDate DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                bookings.add(mapRow(rs)); // add each booking to the linked list
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] GetByCustomer error: " + e.getMessage());
        }
        return bookings;
    }

    // ----------------------------------------------------------------
    // getAllBookings() — All bookings in the system (for admin)
    // Uses ArrayList (Data Structure) — good for TableView binding
    // ----------------------------------------------------------------
    public List<Booking> getAllBookings() {
        // ArrayList: O(1) random access, good for JavaFX TableView
        List<Booking> bookings = new ArrayList<>();
        String sql =
            "SELECT b.*, u.name AS customerName, " +
            "       t.title AS packageTitle, t.destination, t.price AS packagePrice " +
            "FROM bookings b " +
            "JOIN users u         ON b.customerId = u.userId " +
            "JOIN tour_packages t ON b.packageId  = t.packageId " +
            "ORDER BY b.bookingDate DESC";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] GetAll error: " + e.getMessage());
        }
        return bookings;
    }

    // ----------------------------------------------------------------
    // getTotalRevenue() — Sum of all confirmed booking amounts
    // Used on the Admin Dashboard stat card
    // ----------------------------------------------------------------
    public double getTotalRevenue() {
        // COALESCE returns 0 instead of NULL when there are no rows
        String sql = "SELECT COALESCE(SUM(totalAmount), 0) FROM bookings WHERE status = 'CONFIRMED'";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Revenue error: " + e.getMessage());
        }
        return 0;
    }

    // ----------------------------------------------------------------
    // getTotalBookingCount() — Count of confirmed bookings
    // Used on the Admin Dashboard stat card
    // ----------------------------------------------------------------
    public int getTotalBookingCount() {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status = 'CONFIRMED'";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Count error: " + e.getMessage());
        }
        return 0;
    }

    // ----------------------------------------------------------------
    // mapRow() — Converts a ResultSet row into a Booking object
    // ----------------------------------------------------------------
    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("bookingId"));
        b.setCustomerId(rs.getInt("customerId"));
        b.setPackageId(rs.getInt("packageId"));
        b.setBookingDate(rs.getString("bookingDate"));
        b.setNumberOfPersons(rs.getInt("numberOfPersons"));
        b.setTotalAmount(rs.getDouble("totalAmount"));
        b.setStatus(rs.getString("status"));
        // Joined fields from the SELECT
        b.setCustomerName(rs.getString("customerName"));
        b.setPackageTitle(rs.getString("packageTitle"));
        b.setDestination(rs.getString("destination"));
        b.setPackagePrice(rs.getDouble("packagePrice"));
        return b;
    }
}

package com.tourbooking.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Booking — Model Class (OOP: Encapsulation)
 * -----------------------------------------------
 * Represents a tour booking made by a Customer.
 *
 * Relationships (from Class Diagram):
 *   - One Customer can have many Bookings (1 to 0..*)
 *   - Each Booking links to exactly one TourPackage (1 to 0..*)
 *
 * Fields map directly to the bookings table in MySQL.
 * Extra fields (customerName, packageTitle, etc.) are
 * populated by JOIN queries in BookingDAO.
 */
public class Booking {

    /** Primary key from database */
    private int bookingId;

    /** Foreign key: which customer made this booking */
    private int customerId;

    /** Foreign key: which package was booked */
    private int packageId;

    /** Date the booking was made (yyyy-MM-dd format) */
    private String bookingDate;

    /** Number of people included in this booking */
    private int numberOfPersons;

    /** Total cost = numberOfPersons * packagePrice */
    private double totalAmount;

    /** CONFIRMED, CANCELLED, or COMPLETED */
    private String status;

    // ----------------------------------------------------------------
    // Joined display fields (populated by DAO JOIN queries)
    // These are NOT stored in the bookings table — they come from
    // joining with users and tour_packages tables
    // ----------------------------------------------------------------
    private String customerName;   // from users.name
    private String packageTitle;   // from tour_packages.title
    private String destination;    // from tour_packages.destination
    private double packagePrice;   // from tour_packages.price

    // ----------------------------------------------------------------
    // Default constructor (required for DAO mapping)
    // ----------------------------------------------------------------
    public Booking() {}

    // ----------------------------------------------------------------
    // Constructor used when creating a NEW booking
    // Automatically sets bookingDate to today and status to CONFIRMED
    // ----------------------------------------------------------------
    public Booking(int customerId, int packageId, int numberOfPersons, double packagePrice) {
        this.customerId      = customerId;
        this.packageId       = packageId;
        this.numberOfPersons = numberOfPersons;
        // Automatically set booking date to today
        this.bookingDate     = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        // Calculate total: persons × price per person
        this.totalAmount     = numberOfPersons * packagePrice;
        // New bookings always start as CONFIRMED
        this.status          = "CONFIRMED";
    }

    // ----------------------------------------------------------------
    // Getters and Setters — Encapsulation
    // ----------------------------------------------------------------

    public int    getBookingId()                       { return bookingId; }
    public void   setBookingId(int bookingId)          { this.bookingId = bookingId; }

    public int    getCustomerId()                      { return customerId; }
    public void   setCustomerId(int customerId)        { this.customerId = customerId; }

    public int    getPackageId()                       { return packageId; }
    public void   setPackageId(int packageId)          { this.packageId = packageId; }

    public String getBookingDate()                     { return bookingDate; }
    public void   setBookingDate(String bookingDate)   { this.bookingDate = bookingDate; }

    public int    getNumberOfPersons()                 { return numberOfPersons; }
    public void   setNumberOfPersons(int n)            { this.numberOfPersons = n; }

    public double getTotalAmount()                     { return totalAmount; }
    public void   setTotalAmount(double totalAmount)   { this.totalAmount = totalAmount; }

    public String getStatus()                          { return status; }
    public void   setStatus(String status)             { this.status = status; }

    public String getCustomerName()                          { return customerName; }
    public void   setCustomerName(String customerName)       { this.customerName = customerName; }

    public String getPackageTitle()                          { return packageTitle; }
    public void   setPackageTitle(String packageTitle)       { this.packageTitle = packageTitle; }

    public String getDestination()                           { return destination; }
    public void   setDestination(String destination)         { this.destination = destination; }

    public double getPackagePrice()                          { return packagePrice; }
    public void   setPackagePrice(double packagePrice)       { this.packagePrice = packagePrice; }

    @Override
    public String toString() {
        return "Booking#" + bookingId + " | " + packageTitle + " | " + bookingDate + " | $" + totalAmount;
    }
}

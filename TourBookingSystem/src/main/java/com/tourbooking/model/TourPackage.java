package com.tourbooking.model;

/**
 * TourPackage — Model Class (OOP: Encapsulation)
 * -----------------------------------------------
 * Represents a tour package offered by the agency.
 * All fields are private and accessed via getters/setters.
 *
 * Fields map directly to the tour_packages table in MySQL.
 */
public class TourPackage {

    /** Primary key from database */
    private int packageId;

    /** Display name of the package, e.g. "Everest Base Camp Trek" */
    private String title;

    /** Geographic destination, e.g. "Nepal" */
    private String destination;

    /** Number of days the tour lasts */
    private int duration;

    /** Cost per person in USD */
    private double price;

    /** AVAILABLE, FULL, or CANCELLED */
    private String availabilityStatus;

    /** Long description of what the package includes */
    private String description;

    /** Hotel accommodation name */
    private String hotel;

    /** Transport method, e.g. "Domestic Flight + Trek" */
    private String transportation;

    /** Maximum number of people allowed */
    private int maxCapacity;

    /** How many confirmed bookings exist so far */
    private int currentBookings;

    // ----------------------------------------------------------------
    // Default constructor (required for DAO mapping)
    // ----------------------------------------------------------------
    public TourPackage() {}

    // ----------------------------------------------------------------
    // Full constructor
    // ----------------------------------------------------------------
    public TourPackage(int packageId, String title, String destination, int duration,
                       double price, String availabilityStatus, String description,
                       String hotel, String transportation, int maxCapacity, int currentBookings) {
        this.packageId          = packageId;
        this.title              = title;
        this.destination        = destination;
        this.duration           = duration;
        this.price              = price;
        this.availabilityStatus = availabilityStatus;
        this.description        = description;
        this.hotel              = hotel;
        this.transportation     = transportation;
        this.maxCapacity        = maxCapacity;
        this.currentBookings    = currentBookings;
    }

    // ----------------------------------------------------------------
    // Business logic methods
    // ----------------------------------------------------------------

    /**
     * Returns true if the package can still accept bookings.
     * Used to enable/disable the Book button in the UI.
     */
    public boolean checkAvailability() {
        return "AVAILABLE".equals(availabilityStatus) && currentBookings < maxCapacity;
    }

    /**
     * Returns how many seats are still open.
     * Used to set the max value of the persons Spinner.
     */
    public int getRemainingSeats() {
        return maxCapacity - currentBookings;
    }

    // ----------------------------------------------------------------
    // Getters and Setters — Encapsulation
    // ----------------------------------------------------------------

    public int    getPackageId()                           { return packageId; }
    public void   setPackageId(int packageId)              { this.packageId = packageId; }

    public String getTitle()                               { return title; }
    public void   setTitle(String title)                   { this.title = title; }

    public String getDestination()                         { return destination; }
    public void   setDestination(String destination)       { this.destination = destination; }

    public int    getDuration()                            { return duration; }
    public void   setDuration(int duration)                { this.duration = duration; }

    public double getPrice()                               { return price; }
    public void   setPrice(double price)                   { this.price = price; }

    public String getAvailabilityStatus()                  { return availabilityStatus; }
    public void   setAvailabilityStatus(String s)          { this.availabilityStatus = s; }

    public String getDescription()                         { return description; }
    public void   setDescription(String description)       { this.description = description; }

    public String getHotel()                               { return hotel; }
    public void   setHotel(String hotel)                   { this.hotel = hotel; }

    public String getTransportation()                      { return transportation; }
    public void   setTransportation(String t)              { this.transportation = t; }

    public int    getMaxCapacity()                         { return maxCapacity; }
    public void   setMaxCapacity(int maxCapacity)          { this.maxCapacity = maxCapacity; }

    public int    getCurrentBookings()                     { return currentBookings; }
    public void   setCurrentBookings(int currentBookings)  { this.currentBookings = currentBookings; }

    @Override
    public String toString() { return title + " (" + destination + ")"; }
}

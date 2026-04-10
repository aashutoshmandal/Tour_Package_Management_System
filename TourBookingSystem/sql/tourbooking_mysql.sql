-- ============================================================
-- Tour Package Booking System - MySQL Setup Script
-- Run this in MySQL Workbench BEFORE starting the application
-- ============================================================

CREATE DATABASE IF NOT EXISTS tourbooking CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tourbooking;

CREATE TABLE IF NOT EXISTS users (
    userId    INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    email     VARCHAR(150) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    role      ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    phone     VARCHAR(15)  DEFAULT NULL,
    address   VARCHAR(255) DEFAULT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tour_packages (
    packageId          INT AUTO_INCREMENT PRIMARY KEY,
    title              VARCHAR(150)  NOT NULL,
    destination        VARCHAR(150)  NOT NULL,
    duration           INT           NOT NULL,
    price              DECIMAL(10,2) NOT NULL,
    availabilityStatus ENUM('AVAILABLE','FULL','CANCELLED') NOT NULL DEFAULT 'AVAILABLE',
    description        TEXT          DEFAULT NULL,
    hotel              VARCHAR(150)  DEFAULT NULL,
    transportation     VARCHAR(150)  DEFAULT NULL,
    maxCapacity        INT           NOT NULL DEFAULT 20,
    currentBookings    INT           NOT NULL DEFAULT 0,
    createdAt          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bookings (
    bookingId       INT AUTO_INCREMENT PRIMARY KEY,
    customerId      INT           NOT NULL,
    packageId       INT           NOT NULL,
    bookingDate     DATE          NOT NULL,
    numberOfPersons INT           NOT NULL DEFAULT 1,
    totalAmount     DECIMAL(10,2) NOT NULL,
    status          ENUM('CONFIRMED','CANCELLED','COMPLETED') NOT NULL DEFAULT 'CONFIRMED',
    createdAt       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_customer FOREIGN KEY (customerId) REFERENCES users(userId) ON DELETE CASCADE,
    CONSTRAINT fk_package  FOREIGN KEY (packageId)  REFERENCES tour_packages(packageId) ON DELETE CASCADE
);

INSERT IGNORE INTO users (name, email, password, role)
VALUES ('Administrator', 'admin@tourbooking.com', 'admin123', 'ADMIN');

INSERT IGNORE INTO tour_packages (packageId,title,destination,duration,price,description,hotel,transportation,maxCapacity) VALUES
(1,'Everest Base Camp Trek','Nepal',14,1500.00,'An iconic trekking journey to the base of the world''s highest peak.','Yak & Yeti Hotel','Domestic Flight + Trek',15),
(2,'Chitwan Jungle Safari','Chitwan, Nepal',5,450.00,'Explore Chitwan National Park and spot rhinos, tigers and exotic birds.','Sapana Lodge','Bus + Jeep Safari',20),
(3,'Pokhara Lakeside Retreat','Pokhara, Nepal',7,600.00,'Relax by Phewa Lake with views of the Annapurna range.','Hotel Barahi','Tourist Bus',25),
(4,'Lumbini Heritage Tour','Lumbini, Nepal',3,250.00,'Visit the birthplace of Lord Buddha and ancient monasteries.','Lumbini Buddha Garden Hotel','Bus',30),
(5,'Annapurna Circuit','Annapurna, Nepal',21,2200.00,'Complete circuit of the Annapurna massif.','Teahouse Lodges','Domestic Flight + Trek',12);

SELECT 'Setup complete!' AS Status;
SHOW TABLES;

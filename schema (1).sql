-- ============================================================
-- Train Ticket Reservation System - Database Schema
-- ============================================================

DROP DATABASE IF EXISTS train_reservation_db;
CREATE DATABASE train_reservation_db;
USE train_reservation_db;

-- ----------------------------------------------------------
-- Table: users
-- ----------------------------------------------------------
CREATE TABLE users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------
-- Table: trains
-- ----------------------------------------------------------
CREATE TABLE trains (
    train_id        INT AUTO_INCREMENT PRIMARY KEY,
    train_name      VARCHAR(100) NOT NULL,
    source          VARCHAR(50)  NOT NULL,
    destination     VARCHAR(50)  NOT NULL,
    total_seats     INT NOT NULL,
    available_seats INT NOT NULL,
    departure_time  VARCHAR(20)  DEFAULT '00:00',
    fare            DOUBLE       DEFAULT 0.0
);

-- ----------------------------------------------------------
-- Table: passengers
-- ----------------------------------------------------------
CREATE TABLE passengers (
    passenger_id    INT AUTO_INCREMENT PRIMARY KEY,
    passenger_name  VARCHAR(100) NOT NULL,
    age             INT NOT NULL,
    gender          VARCHAR(10)  NOT NULL
);

-- ----------------------------------------------------------
-- Table: bookings
-- ----------------------------------------------------------
CREATE TABLE bookings (
    booking_id      INT AUTO_INCREMENT PRIMARY KEY,
    pnr_number      VARCHAR(20) NOT NULL UNIQUE,
    user_id         INT NOT NULL,
    train_id        INT NOT NULL,
    passenger_id    INT NOT NULL,
    booking_date    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    seat_number     INT NOT NULL,
    status          VARCHAR(20) DEFAULT 'CONFIRMED',  -- CONFIRMED / CANCELLED
    CONSTRAINT fk_booking_user      FOREIGN KEY (user_id)      REFERENCES users(user_id),
    CONSTRAINT fk_booking_train     FOREIGN KEY (train_id)     REFERENCES trains(train_id),
    CONSTRAINT fk_booking_passenger FOREIGN KEY (passenger_id) REFERENCES passengers(passenger_id)
);

-- ----------------------------------------------------------
-- Table: cancellations
-- ----------------------------------------------------------
CREATE TABLE cancellations (
    cancellation_id   INT AUTO_INCREMENT PRIMARY KEY,
    booking_id        INT NOT NULL,
    cancellation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cancel_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
);

-- ----------------------------------------------------------
-- Sample data (optional)
-- ----------------------------------------------------------
INSERT INTO trains (train_name, source, destination, total_seats, available_seats, departure_time, fare) VALUES
('Rajdhani Express',  'Delhi',     'Mumbai',    100, 100, '16:00', 1500.00),
('Shatabdi Express',  'Delhi',     'Chandigarh', 80,  80, '07:30',  650.00),
('Duronto Express',   'Kolkata',   'Mumbai',     90,  90, '21:15', 1750.00),
('Garib Rath',        'Hyderabad', 'Delhi',     120, 120, '14:00',  950.00);

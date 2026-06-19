# Train Ticket Reservation System

A console-based Train Ticket Reservation System built with **Java, JDBC, and MySQL**,
following standard OOP / DAO design principles.

## Features

- **User Registration & Login** — create an account, log in with username/password
- **Train Management (Admin)** — add, update, delete, and list trains
- **Ticket Reservation** — search trains by source/destination, book a ticket,
  auto-generated PNR, auto-allocated seat number
- **Ticket Cancellation** — cancel by PNR, seat automatically returned to the pool
- **Ticket Status** — look up full passenger/train details by PNR
- **Admin Module** — separate admin login, manage trains, view all bookings,
  view cancelled tickets

## Project Structure

```
TrainReservationSystem/
├── sql/
│   └── schema.sql                 # database + tables + sample data
└── src/com/train/
    ├── Main.java                  # console menu / entry point
    ├── model/
    │   ├── User.java
    │   ├── Train.java
    │   ├── Passenger.java
    │   └── Booking.java
    ├── dao/
    │   ├── UserDAO.java           # register / login
    │   ├── TrainDAO.java          # train CRUD + search
    │   └── BookingDAO.java        # booking, cancellation, PNR lookup
    └── util/
        └── DBConnection.java      # JDBC connection manager
```

## Database Schema

5 tables, matching the spec: `users`, `trains`, `passengers`, `bookings`,
`cancellations` (with foreign keys linking bookings → users/trains/passengers,
and cancellations → bookings). Run `sql/schema.sql` in MySQL to create
everything, including a few sample trains.

## Setup Instructions (IntelliJ IDEA)

1. **Install MySQL** and make sure it's running.
2. **Create the database**:
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
3. **Download the MySQL JDBC driver** (`mysql-connector-j`, e.g. version 8.x)
   from https://dev.mysql.com/downloads/connector/j/ and add the `.jar` to
   your IntelliJ project's classpath:
   - `File → Project Structure → Libraries → + → Java` → select the jar.
4. **Open this folder as a project** in IntelliJ (`src` as the Sources Root).
5. **Update credentials** in `src/com/train/util/DBConnection.java`:
   ```java
   private static final String DB_USER = "root";
   private static final String DB_PASSWORD = "your_mysql_password";
   ```
6. **Run `Main.java`.**

## Default Admin Login

```
Username: mahi2kx
Password: mahi@143
```
(Hardcoded in `Main.java` for simplicity — change `ADMIN_USERNAME` /
`ADMIN_PASSWORD` there, or replace with a DB-backed admin table if you'd
like persistent/multiple admin accounts.)

## How Key Features Work

- **PNR Generation**: `BookingDAO.generatePNR()` creates a random unique
  10-digit numeric PNR for every booking.
- **Seat Allocation**: seat number = `total_seats - available_seats + 1`
  at the moment of booking, computed inside a DB transaction with
  `SELECT ... FOR UPDATE` to avoid race conditions.
- **Transactions**: booking and cancellation each wrap multiple inserts/
  updates (passenger, booking, cancellation, seat count) in a single
  JDBC transaction (`setAutoCommit(false)` + `commit()`/`rollback()`) so
  partial failures can't corrupt seat counts.
- **Exception Handling**: all DAO methods catch `SQLException` (including
  `SQLIntegrityConstraintViolationException` for duplicate usernames/
  emails or FK conflicts on delete) and return clean boolean/null results
  instead of crashing; `Main.java` validates all numeric console input.

## Notes / Possible Extensions

- Passwords are stored in plain text for simplicity — for production use,
  hash them (e.g. with BCrypt) before storing.
- Admin credentials are hardcoded; swap in an `admins` table for a more
  realistic multi-admin setup.
- You could add date-based train schedules (currently one row per train,
  not per travel date).

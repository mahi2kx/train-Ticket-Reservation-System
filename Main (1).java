package com.train;

import com.train.dao.BookingDAO;
import com.train.dao.TrainDAO;
import com.train.dao.UserDAO;
import com.train.model.Passenger;
import com.train.model.Train;
import com.train.model.User;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final UserDAO userDAO = new UserDAO();
    private static final TrainDAO trainDAO = new TrainDAO();
    private static final BookingDAO bookingDAO = new BookingDAO();

    // Hardcoded admin credentials (simple approach for this project)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private static User loggedInUser = null;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   TRAIN TICKET RESERVATION SYSTEM");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    if (userLogin()) {
                        userMenu();
                    }
                    break;
                case 3:
                    if (adminLogin()) {
                        adminMenu();
                    }
                    break;
                case 4:
                    running = false;
                    System.out.println("Thank you for using the Train Reservation System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        sc.close();
    }

    // =========================================================
    // MAIN MENU
    // =========================================================

    private static void printMainMenu() {
        System.out.println("\n----------- MAIN MENU -----------");
        System.out.println("1. Register New User");
        System.out.println("2. User Login");
        System.out.println("3. Admin Login");
        System.out.println("4. Exit");
    }

    // =========================================================
    // USER REGISTRATION / LOGIN
    // =========================================================

    private static void registerUser() {
        System.out.println("\n--- User Registration ---");
        System.out.print("Choose a username: ");
        String username = sc.nextLine().trim();

        if (userDAO.usernameExists(username)) {
            System.out.println("That username is already taken. Please choose another.");
            return;
        }

        System.out.print("Choose a password: ");
        String password = sc.nextLine().trim();
        System.out.print("Enter your email: ");
        String email = sc.nextLine().trim();

        User user = new User(username, password, email);
        boolean success = userDAO.registerUser(user);

        if (success) {
            System.out.println("Registration successful! You can now log in.");
        } else {
            System.out.println("Registration failed. Please try again.");
        }
    }

    private static boolean userLogin() {
        System.out.println("\n--- User Login ---");
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        User user = userDAO.login(username, password);
        if (user != null) {
            loggedInUser = user;
            System.out.println("Login successful. Welcome, " + user.getUsername() + "!");
            return true;
        } else {
            System.out.println("Invalid username or password.");
            return false;
        }
    }

    private static boolean adminLogin() {
        System.out.println("\n--- Admin Login ---");
        System.out.print("Admin username: ");
        String username = sc.nextLine().trim();
        System.out.print("Admin password: ");
        String password = sc.nextLine().trim();

        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            System.out.println("Admin login successful.");
            return true;
        } else {
            System.out.println("Invalid admin credentials.");
            return false;
        }
    }

    // =========================================================
    // USER MENU (Search / Book / Cancel / PNR Status)
    // =========================================================

    private static void userMenu() {
        boolean inUserMenu = true;
        while (inUserMenu) {
            System.out.println("\n----------- USER MENU (" + loggedInUser.getUsername() + ") -----------");
            System.out.println("1. Search Trains");
            System.out.println("2. Book Ticket");
            System.out.println("3. Cancel Ticket");
            System.out.println("4. Check PNR Status");
            System.out.println("5. Logout");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    searchTrains();
                    break;
                case 2:
                    bookTicket();
                    break;
                case 3:
                    cancelTicket();
                    break;
                case 4:
                    checkPNRStatus();
                    break;
                case 5:
                    loggedInUser = null;
                    inUserMenu = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void searchTrains() {
        System.out.println("\n--- Search Trains ---");
        System.out.print("Source: ");
        String source = sc.nextLine().trim();
        System.out.print("Destination: ");
        String destination = sc.nextLine().trim();

        List<Train> results = trainDAO.searchTrains(source, destination);
        if (results.isEmpty()) {
            System.out.println("No trains found for that route.");
        } else {
            System.out.println("\nAvailable Trains:");
            for (Train t : results) {
                System.out.println(t);
            }
        }
    }

    private static void bookTicket() {
        System.out.println("\n--- Book Ticket ---");
        int trainId = readInt("Enter Train ID (use 'Search Trains' to find one): ");

        Train train = trainDAO.getTrainById(trainId);
        if (train == null) {
            System.out.println("Train not found.");
            return;
        }
        if (train.getAvailableSeats() <= 0) {
            System.out.println("Sorry, this train is fully booked.");
            return;
        }

        System.out.println("Selected: " + train);

        System.out.print("Passenger name: ");
        String name = sc.nextLine().trim();
        int age = readInt("Passenger age: ");
        System.out.print("Passenger gender (M/F/O): ");
        String gender = sc.nextLine().trim();

        Passenger passenger = new Passenger(name, age, gender);
        String pnr = bookingDAO.bookTicket(loggedInUser.getUserId(), trainId, passenger);

        if (pnr != null) {
            System.out.println("\nBooking confirmed!");
            System.out.println("Your PNR Number: " + pnr);
            System.out.println("Please save this PNR to check status or cancel your ticket later.");
        } else {
            System.out.println("Booking failed. Please try again.");
        }
    }

    private static void cancelTicket() {
        System.out.println("\n--- Cancel Ticket ---");
        System.out.print("Enter PNR number: ");
        String pnr = sc.nextLine().trim();

        boolean success = bookingDAO.cancelTicket(pnr);
        if (success) {
            System.out.println("Ticket cancelled successfully. Seat has been released.");
        } else {
            System.out.println("Could not cancel ticket. Please check the PNR and try again.");
        }
    }

    private static void checkPNRStatus() {
        System.out.println("\n--- Check PNR Status ---");
        System.out.print("Enter PNR number: ");
        String pnr = sc.nextLine().trim();

        BookingDAO.BookingDetails d = bookingDAO.getBookingByPNR(pnr);
        if (d == null) {
            System.out.println("No booking found with that PNR.");
            return;
        }
        printBookingDetails(d);
    }

    // =========================================================
    // ADMIN MENU
    // =========================================================

    private static void adminMenu() {
        boolean inAdminMenu = true;
        while (inAdminMenu) {
            System.out.println("\n----------- ADMIN MENU -----------");
            System.out.println("1. Add Train");
            System.out.println("2. Update Train");
            System.out.println("3. Delete Train");
            System.out.println("4. View All Trains");
            System.out.println("5. View All Bookings");
            System.out.println("6. View Cancelled Tickets");
            System.out.println("7. Logout");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    addTrain();
                    break;
                case 2:
                    updateTrain();
                    break;
                case 3:
                    deleteTrain();
                    break;
                case 4:
                    viewAllTrains();
                    break;
                case 5:
                    viewAllBookings();
                    break;
                case 6:
                    viewCancelledTickets();
                    break;
                case 7:
                    inAdminMenu = false;
                    System.out.println("Admin logged out.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addTrain() {
        System.out.println("\n--- Add Train ---");
        System.out.print("Train name: ");
        String name = sc.nextLine().trim();
        System.out.print("Source: ");
        String source = sc.nextLine().trim();
        System.out.print("Destination: ");
        String destination = sc.nextLine().trim();
        int totalSeats = readInt("Total seats: ");
        System.out.print("Departure time (e.g. 14:30): ");
        String departure = sc.nextLine().trim();
        double fare = readDouble("Fare: ");

        Train train = new Train(name, source, destination, totalSeats, departure, fare);
        boolean success = trainDAO.addTrain(train);

        System.out.println(success ? "Train added successfully." : "Failed to add train.");
    }

    private static void updateTrain() {
        System.out.println("\n--- Update Train ---");
        int trainId = readInt("Enter Train ID to update: ");
        Train existing = trainDAO.getTrainById(trainId);
        if (existing == null) {
            System.out.println("Train not found.");
            return;
        }

        System.out.println("Current details: " + existing);
        System.out.println("Enter new details (press Enter to keep current value):");

        System.out.print("Train name [" + existing.getTrainName() + "]: ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) existing.setTrainName(name);

        System.out.print("Source [" + existing.getSource() + "]: ");
        String source = sc.nextLine().trim();
        if (!source.isEmpty()) existing.setSource(source);

        System.out.print("Destination [" + existing.getDestination() + "]: ");
        String destination = sc.nextLine().trim();
        if (!destination.isEmpty()) existing.setDestination(destination);

        System.out.print("Total seats [" + existing.getTotalSeats() + "]: ");
        String totalSeatsStr = sc.nextLine().trim();
        if (!totalSeatsStr.isEmpty()) {
            int newTotal = Integer.parseInt(totalSeatsStr);
            int booked = existing.getTotalSeats() - existing.getAvailableSeats();
            existing.setTotalSeats(newTotal);
            existing.setAvailableSeats(Math.max(0, newTotal - booked));
        }

        System.out.print("Departure time [" + existing.getDepartureTime() + "]: ");
        String departure = sc.nextLine().trim();
        if (!departure.isEmpty()) existing.setDepartureTime(departure);

        System.out.print("Fare [" + existing.getFare() + "]: ");
        String fareStr = sc.nextLine().trim();
        if (!fareStr.isEmpty()) existing.setFare(Double.parseDouble(fareStr));

        boolean success = trainDAO.updateTrain(existing);
        System.out.println(success ? "Train updated successfully." : "Failed to update train.");
    }

    private static void deleteTrain() {
        System.out.println("\n--- Delete Train ---");
        int trainId = readInt("Enter Train ID to delete: ");
        boolean success = trainDAO.deleteTrain(trainId);
        System.out.println(success ? "Train deleted successfully." : "Failed to delete train.");
    }

    private static void viewAllTrains() {
        System.out.println("\n--- All Trains ---");
        List<Train> trains = trainDAO.getAllTrains();
        if (trains.isEmpty()) {
            System.out.println("No trains found.");
        } else {
            for (Train t : trains) {
                System.out.println(t);
            }
        }
    }

    private static void viewAllBookings() {
        System.out.println("\n--- All Bookings ---");
        List<BookingDAO.BookingDetails> bookings = bookingDAO.getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
        } else {
            for (BookingDAO.BookingDetails d : bookings) {
                printBookingDetails(d);
                System.out.println("-----------------------------------------");
            }
        }
    }

    private static void viewCancelledTickets() {
        System.out.println("\n--- Cancelled Tickets ---");
        List<BookingDAO.BookingDetails> cancelled = bookingDAO.getCancelledBookings();
        if (cancelled.isEmpty()) {
            System.out.println("No cancelled tickets found.");
        } else {
            for (BookingDAO.BookingDetails d : cancelled) {
                printBookingDetails(d);
                System.out.println("-----------------------------------------");
            }
        }
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private static void printBookingDetails(BookingDAO.BookingDetails d) {
        System.out.println("PNR Number     : " + d.pnrNumber);
        System.out.println("Status         : " + d.status);
        System.out.println("Train          : " + d.trainName);
        System.out.println("Route          : " + d.source + " -> " + d.destination);
        System.out.println("Departure Time : " + d.departureTime);
        System.out.println("Seat Number    : " + d.seatNumber);
        System.out.println("Fare           : Rs." + d.fare);
        System.out.println("Passenger Name : " + d.passengerName);
        System.out.println("Age / Gender   : " + d.age + " / " + d.gender);
        System.out.println("Booking Date   : " + d.bookingDate);
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}

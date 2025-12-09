package com.flight.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class providing a console-based interface for the Flight Reservation System.
 */
public class FlightReservationApp {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private FlightService flightService;
    private Scanner scanner;

    public FlightReservationApp() {
        this.flightService = new FlightService();
        this.scanner = new Scanner(System.in);
        initializeSampleFlights();
    }

    /**
     * Initializes the service with sample flight data for demonstration purposes.
     */
    private void initializeSampleFlights() {
        LocalDateTime now = LocalDateTime.now();
        
        flightService.addFlight(new Flight("AA101", "New York", now.plusDays(1).withHour(10).withMinute(0), 50));
        flightService.addFlight(new Flight("AA102", "New York", now.plusDays(1).withHour(14).withMinute(30), 30));
        flightService.addFlight(new Flight("UA201", "Los Angeles", now.plusDays(2).withHour(8).withMinute(0), 40));
        flightService.addFlight(new Flight("UA202", "Los Angeles", now.plusDays(2).withHour(16).withMinute(0), 25));
        flightService.addFlight(new Flight("DL301", "Chicago", now.plusDays(1).withHour(12).withMinute(0), 35));
        flightService.addFlight(new Flight("DL302", "Chicago", now.plusDays(3).withHour(9).withMinute(30), 20));
        flightService.addFlight(new Flight("SW401", "Miami", now.plusDays(2).withHour(11).withMinute(0), 45));
    }

   
    public static void main(String[] args) {
        FlightReservationApp app = new FlightReservationApp();
        app.run();
    }

 
    public void run() {
        System.out.println("========================================");
        System.out.println("   Flight Reservation System");
        System.out.println("========================================");
        System.out.println();

        boolean running = true;
        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        searchFlights();
                        break;
                    case "2":
                        bookFlight();
                        break;
                    case "3":
                        viewReservations();
                        break;
                    case "4":
                        running = false;
                        System.out.println("\nThank you for using the Flight Reservation System. Goodbye!");
                        break;
                    default:
                        System.out.println("\nInvalid choice. Please enter a number between 1 and 4.");
                }
            } catch (Exception e) {
                System.out.println("\nError: " + e.getMessage());
            }
            System.out.println();
        }

        scanner.close();
    }

   
    private void displayMenu() {
        System.out.println("Please select an option:");
        System.out.println("1. Search for flights");
        System.out.println("2. Book a flight");
        System.out.println("3. View my reservations");
        System.out.println("4. Exit");
        System.out.print("\nEnter your choice: ");
    }

   
    private void searchFlights() {
        System.out.println("\n--- Search for Flights ---");
        System.out.print("Enter destination: ");
        String destination = scanner.nextLine().trim();

        if (destination.isEmpty()) {
            System.out.println("Destination cannot be empty.");
            return;
        }

        System.out.print("Enter date (yyyy-MM-dd): ");
        String dateInput = scanner.nextLine().trim();

        LocalDateTime searchDate;
        try {
            searchDate = LocalDateTime.parse(dateInput + " 00:00", DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd format.");
            return;
        }

        List<Flight> flights = flightService.searchFlights(destination, searchDate);

        if (flights.isEmpty()) {
            System.out.println("\nNo available flights found to " + destination + " on " + dateInput);
        } else {
            System.out.println("\nFound " + flights.size() + " available flight(s):");
            System.out.println("------------------------------------------------");
            for (int i = 0; i < flights.size(); i++) {
                Flight flight = flights.get(i);
                System.out.printf("%d. Flight: %s\n", i + 1, flight.getFlightNumber());
                System.out.printf("   Destination: %s\n", flight.getDestination());
                System.out.printf("   Departure: %s\n", flight.getDepartureTime().format(DATE_TIME_FORMATTER));
                System.out.printf("   Available Seats: %d\n", flight.getAvailableSeats());
                System.out.println();
            }
        }
    }

    
    private void bookFlight() {
        System.out.println("\n--- Book a Flight ---");
        System.out.print("Enter your name: ");
        String customerName = scanner.nextLine().trim();

        if (customerName.isEmpty()) {
            System.out.println("Customer name cannot be empty.");
            return;
        }

        System.out.print("Enter flight number: ");
        String flightNumber = scanner.nextLine().trim();

        if (flightNumber.isEmpty()) {
            System.out.println("Flight number cannot be empty.");
            return;
        }

        // Find the flight
        Flight selectedFlight = null;
        for (Flight flight : flightService.getAllFlights()) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                selectedFlight = flight;
                break;
            }
        }

        if (selectedFlight == null) {
            System.out.println("Flight " + flightNumber + " not found.");
            return;
        }

        System.out.print("Enter number of seats: ");
        String seatsInput = scanner.nextLine().trim();

        int seats;
        try {
            seats = Integer.parseInt(seatsInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number of seats.");
            return;
        }

        try {
            Reservation reservation = flightService.bookFlight(customerName, selectedFlight, seats);
            System.out.println("\n✓ Booking successful!");
            System.out.println("Reservation Details:");
            System.out.println("  Customer: " + reservation.getCustomerName());
            System.out.println("  Flight: " + reservation.getFlight().getFlightNumber());
            System.out.println("  Destination: " + reservation.getFlight().getDestination());
            System.out.println("  Departure: " + reservation.getFlight().getDepartureTime().format(DATE_TIME_FORMATTER));
            System.out.println("  Seats Booked: " + reservation.getSeatsBooked());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    /**
     * Handles viewing reservations for a customer.
     */
    private void viewReservations() {
        System.out.println("\n--- View My Reservations ---");
        System.out.print("Enter your name: ");
        String customerName = scanner.nextLine().trim();

        if (customerName.isEmpty()) {
            System.out.println("Customer name cannot be empty.");
            return;
        }

        List<Reservation> reservations = flightService.getReservationsByCustomer(customerName);

        if (reservations.isEmpty()) {
            System.out.println("\nNo reservations found for " + customerName);
        } else {
            System.out.println("\nReservations for " + customerName + ":");
            System.out.println("------------------------------------------------");
            for (int i = 0; i < reservations.size(); i++) {
                Reservation reservation = reservations.get(i);
                Flight flight = reservation.getFlight();
                System.out.printf("%d. Flight: %s\n", i + 1, flight.getFlightNumber());
                System.out.printf("   Destination: %s\n", flight.getDestination());
                System.out.printf("   Departure: %s\n", flight.getDepartureTime().format(DATE_TIME_FORMATTER));
                System.out.printf("   Seats Booked: %d\n", reservation.getSeatsBooked());
                System.out.println();
            }
        }
    }
}


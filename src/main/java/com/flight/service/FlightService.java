package com.flight.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class FlightService {
    private List<Flight> flights;
    private List<Reservation> reservations;

   
    public FlightService() {
        this.flights = new ArrayList<>();
        this.reservations = new ArrayList<>();
    }

    /**
     * Adds a flight to the service's flight list.
     * This method is useful for initializing the service with flight data.
     *
     * @param flight the flight to add
     * @throws IllegalArgumentException if flight is null or already exists
     */
    public void addFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (flights.contains(flight)) {
            throw new IllegalArgumentException("Flight with number " + flight.getFlightNumber() + " already exists");
        }
        flights.add(flight);
    }

    /**
     * Searches for available flights to a given destination on a specified date.
     *
     * @param destination the destination city to search for
     * @param date        the date to search for flights (time is ignored, only date is considered)
     * @return a list of flights matching the destination and date, ordered by departure time
     */
    public List<Flight> searchFlights(String destination, LocalDateTime date) {
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination cannot be null or empty");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }

        LocalDate searchDate = date.toLocalDate();
        String destinationLower = destination.trim().toLowerCase();

        return flights.stream()
                .filter(flight -> flight.getDestination().toLowerCase().equals(destinationLower))
                .filter(flight -> flight.getDepartureTime().toLocalDate().equals(searchDate))
                .filter(flight -> flight.getAvailableSeats() > 0)
                .sorted((f1, f2) -> f1.getDepartureTime().compareTo(f2.getDepartureTime()))
                .collect(Collectors.toList());
    }

    /**
     * Books a flight reservation for a customer.
     * Ensures that available seats do not go below zero.
     *
     * @param customerName the name of the customer making the reservation
     * @param flight        the flight to book
     * @param seats        the number of seats to book
     * @return a Reservation object if booking is successful
     * @throws IllegalArgumentException if customer name is invalid, flight is null, seats is invalid,
     *                                  or if there are not enough available seats
     */
    public Reservation bookFlight(String customerName, Flight flight, int seats) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be null or empty");
        }
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (seats <= 0) {
            throw new IllegalArgumentException("Number of seats must be greater than zero");
        }

        // Check if flight exists in our system
        if (!flights.contains(flight)) {
            throw new IllegalArgumentException("Flight " + flight.getFlightNumber() + " is not available in the system");
        }

        // Get the current flight from our list to ensure we're working with the latest data
        Flight currentFlight = flights.get(flights.indexOf(flight));

        // Check if there are enough available seats
        if (!currentFlight.hasAvailableSeats(seats)) {
            throw new IllegalArgumentException(
                    String.format("Not enough available seats. Requested: %d, Available: %d",
                            seats, currentFlight.getAvailableSeats()));
        }

        // Ensure available seats won't go below zero
        if (currentFlight.getAvailableSeats() - seats < 0) {
            throw new IllegalStateException("Booking would result in negative available seats");
        }

        // Create reservation
        Reservation reservation = new Reservation(customerName, currentFlight, seats);

        // Reduce available seats
        currentFlight.reduceAvailableSeats(seats);

        // Add reservation to the list
        reservations.add(reservation);

        return reservation;
    }

    /**
     * Gets all reservations for a specific customer.
     *
     * @param customerName the name of the customer
     * @return a list of reservations for the customer
     */
    public List<Reservation> getReservationsByCustomer(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be null or empty");
        }

        String nameLower = customerName.trim().toLowerCase();
        return reservations.stream()
                .filter(reservation -> reservation.getCustomerName().toLowerCase().equals(nameLower))
                .collect(Collectors.toList());
    }

    /**
     * Gets all flights in the system.
     *
     * @return a copy of the flights list
     */
    public List<Flight> getAllFlights() {
        return new ArrayList<>(flights);
    }

    /**
     * Gets all reservations in the system.
     *
     * @return a copy of the reservations list
     */
    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }
}


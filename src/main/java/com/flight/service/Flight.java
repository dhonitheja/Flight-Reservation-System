package com.flight.service;

import java.time.LocalDateTime;
import java.util.Objects;


public class Flight {
    private String flightNumber;
    private String destination;
    private LocalDateTime departureTime;
    private int availableSeats;

    /**
     * Constructs a new Flight instance.
     *
     * @param flightNumber   the unique flight number
     * @param destination    the destination city
     * @param departureTime  the departure date and time
     * @param availableSeats the number of available seats
     */
    public Flight(String flightNumber, String destination, LocalDateTime departureTime, int availableSeats) {
        if (flightNumber == null || flightNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Flight number cannot be null or empty");
        }
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination cannot be null or empty");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time cannot be null");
        }
        if (availableSeats < 0) {
            throw new IllegalArgumentException("Available seats cannot be negative");
        }

        this.flightNumber = flightNumber.trim();
        this.destination = destination.trim();
        this.departureTime = departureTime;
        this.availableSeats = availableSeats;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    /**
     * Reduces the number of available seats by the specified amount.
     *
     * @param seats the number of seats to reduce
     * @throws IllegalArgumentException if seats is negative or exceeds available seats
     */
    public void reduceAvailableSeats(int seats) {
        if (seats < 0) {
            throw new IllegalArgumentException("Cannot reduce seats by a negative number");
        }
        if (seats > availableSeats) {
            throw new IllegalArgumentException("Cannot reduce seats beyond available seats");
        }
        this.availableSeats -= seats;
    }

    /**
     * Checks if the flight has available seats for the requested number.
     *
     * @param seats the number of seats requested
     * @return true if there are enough available seats, false otherwise
     */
    public boolean hasAvailableSeats(int seats) {
        return seats > 0 && seats <= availableSeats;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Flight flight = (Flight) o;
        return Objects.equals(flightNumber, flight.flightNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flightNumber);
    }

    @Override
    public String toString() {
        return String.format("Flight{flightNumber='%s', destination='%s', departureTime=%s, availableSeats=%d}",
                flightNumber, destination, departureTime, availableSeats);
    }
}


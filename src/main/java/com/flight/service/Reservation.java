package com.flight.service;

import java.util.Objects;

/**
 * Represents a customer's flight reservation.
 */
public class Reservation {
    private String customerName;
    private Flight flight;
    private int seatsBooked;

    /**
     * Constructs a new Reservation instance.
     *
     * @param customerName the name of the customer making the reservation
     * @param flight       the flight being reserved
     * @param seatsBooked  the number of seats booked
     */
    public Reservation(String customerName, Flight flight, int seatsBooked) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be null or empty");
        }
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (seatsBooked <= 0) {
            throw new IllegalArgumentException("Seats booked must be greater than zero");
        }

        this.customerName = customerName.trim();
        this.flight = flight;
        this.seatsBooked = seatsBooked;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Flight getFlight() {
        return flight;
    }

    public int getSeatsBooked() {
        return seatsBooked;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Reservation that = (Reservation) o;
        return seatsBooked == that.seatsBooked &&
                Objects.equals(customerName, that.customerName) &&
                Objects.equals(flight, that.flight);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerName, flight, seatsBooked);
    }

    @Override
    public String toString() {
        return String.format("Reservation{customerName='%s', flight=%s, seatsBooked=%d}",
                customerName, flight.getFlightNumber(), seatsBooked);
    }
}


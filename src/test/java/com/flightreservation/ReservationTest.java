package com.flightreservation;

import org.junit.jupiter.api.Test;

import com.flight.service.Flight;
import com.flight.service.Reservation;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;


class ReservationTest {
    private Flight flight;

    @BeforeEach
    void setUp() {
        LocalDateTime departureTime = LocalDateTime.of(2024, 6, 15, 10, 30);
        flight = new Flight("AA101", "New York", departureTime, 50);
    }

    @Test
    void testReservationCreation() {
        Reservation reservation = new Reservation("John Doe", flight, 2);
        assertEquals("John Doe", reservation.getCustomerName());
        assertEquals(flight, reservation.getFlight());
        assertEquals(2, reservation.getSeatsBooked());
    }

    @Test
    void testReservationCreationWithNullCustomerName() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation(null, flight, 2);
        });
    }

    @Test
    void testReservationCreationWithEmptyCustomerName() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("", flight, 2);
        });
    }

    @Test
    void testReservationCreationWithNullFlight() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("John Doe", null, 2);
        });
    }

    @Test
    void testReservationCreationWithZeroSeats() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("John Doe", flight, 0);
        });
    }

    @Test
    void testReservationCreationWithNegativeSeats() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("John Doe", flight, -1);
        });
    }

    @Test
    void testEquals() {
        Reservation reservation1 = new Reservation("John Doe", flight, 2);
        Reservation reservation2 = new Reservation("John Doe", flight, 2);
        Reservation reservation3 = new Reservation("Jane Doe", flight, 2);
        Reservation reservation4 = new Reservation("John Doe", flight, 3);

        assertEquals(reservation1, reservation2);
        assertNotEquals(reservation1, reservation3);
        assertNotEquals(reservation1, reservation4);
    }

    @Test
    void testHashCode() {
        Reservation reservation1 = new Reservation("John Doe", flight, 2);
        Reservation reservation2 = new Reservation("John Doe", flight, 2);

        assertEquals(reservation1.hashCode(), reservation2.hashCode());
    }

    @Test
    void testToString() {
        Reservation reservation = new Reservation("John Doe", flight, 2);
        String toString = reservation.toString();
        assertTrue(toString.contains("John Doe"));
        assertTrue(toString.contains("AA101"));
        assertTrue(toString.contains("2"));
    }
}


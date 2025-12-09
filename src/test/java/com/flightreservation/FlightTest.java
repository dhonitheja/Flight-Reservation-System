package com.flightreservation;

import org.junit.jupiter.api.Test;

import com.flight.service.Flight;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;


class FlightTest {
    private LocalDateTime departureTime;

    @BeforeEach
    void setUp() {
        departureTime = LocalDateTime.of(2024, 6, 15, 10, 30);
    }

    @Test
    void testFlightCreation() {
        Flight flight = new Flight("AA101", "New York", departureTime, 50);
        assertEquals("AA101", flight.getFlightNumber());
        assertEquals("New York", flight.getDestination());
        assertEquals(departureTime, flight.getDepartureTime());
        assertEquals(50, flight.getAvailableSeats());
    }

    @Test
    void testFlightCreationWithNullFlightNumber() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Flight(null, "New York", departureTime, 50);
        });
    }

    @Test
    void testFlightCreationWithEmptyFlightNumber() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Flight("", "New York", departureTime, 50);
        });
    }

    @Test
    void testFlightCreationWithNullDestination() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Flight("AA101", null, departureTime, 50);
        });
    }

    @Test
    void testFlightCreationWithNullDepartureTime() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Flight("AA101", "New York", null, 50);
        });
    }

    @Test
    void testFlightCreationWithNegativeSeats() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Flight("AA101", "New York", departureTime, -1);
        });
    }

    @Test
    void testHasAvailableSeats() {
        Flight flight = new Flight("AA101", "New York", departureTime, 50);
        assertTrue(flight.hasAvailableSeats(30));
        assertTrue(flight.hasAvailableSeats(50));
        assertFalse(flight.hasAvailableSeats(51));
        assertFalse(flight.hasAvailableSeats(0));
        assertFalse(flight.hasAvailableSeats(-1));
    }

    @Test
    void testReduceAvailableSeats() {
        Flight flight = new Flight("AA101", "New York", departureTime, 50);
        flight.reduceAvailableSeats(20);
        assertEquals(30, flight.getAvailableSeats());
    }

    @Test
    void testReduceAvailableSeatsThrowsExceptionWhenExceeding() {
        Flight flight = new Flight("AA101", "New York", departureTime, 50);
        assertThrows(IllegalArgumentException.class, () -> {
            flight.reduceAvailableSeats(51);
        });
    }

    @Test
    void testReduceAvailableSeatsThrowsExceptionWhenNegative() {
        Flight flight = new Flight("AA101", "New York", departureTime, 50);
        assertThrows(IllegalArgumentException.class, () -> {
            flight.reduceAvailableSeats(-1);
        });
    }

    @Test
    void testEquals() {
        Flight flight1 = new Flight("AA101", "New York", departureTime, 50);
        Flight flight2 = new Flight("AA101", "Los Angeles", departureTime.plusDays(1), 30);
        Flight flight3 = new Flight("AA102", "New York", departureTime, 50);

        assertEquals(flight1, flight2); // Same flight number
        assertNotEquals(flight1, flight3); // Different flight number
    }

    @Test
    void testHashCode() {
        Flight flight1 = new Flight("AA101", "New York", departureTime, 50);
        Flight flight2 = new Flight("AA101", "Los Angeles", departureTime.plusDays(1), 30);

        assertEquals(flight1.hashCode(), flight2.hashCode());
    }

    @Test
    void testToString() {
        Flight flight = new Flight("AA101", "New York", departureTime, 50);
        String toString = flight.toString();
        assertTrue(toString.contains("AA101"));
        assertTrue(toString.contains("New York"));
        assertTrue(toString.contains("50"));
    }
}


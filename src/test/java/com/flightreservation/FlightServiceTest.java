package com.flightreservation;

import org.junit.jupiter.api.Test;

import com.flight.service.Flight;
import com.flight.service.FlightService;
import com.flight.service.Reservation;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;


class FlightServiceTest {
    private FlightService flightService;
    private LocalDateTime baseDateTime;

    @BeforeEach
    void setUp() {
        flightService = new FlightService();
        baseDateTime = LocalDateTime.of(2024, 6, 15, 10, 30);

        // Add sample flights for testing
        flightService.addFlight(new Flight("AA101", "New York", baseDateTime, 50));
        flightService.addFlight(new Flight("AA102", "New York", baseDateTime.plusHours(4), 30));
        flightService.addFlight(new Flight("UA201", "Los Angeles", baseDateTime.plusDays(1), 40));
        flightService.addFlight(new Flight("DL301", "Chicago", baseDateTime, 35));
    }

    @Test
    void testAddFlight() {
        Flight newFlight = new Flight("SW401", "Miami", baseDateTime.plusDays(2), 45);
        flightService.addFlight(newFlight);
        
        List<Flight> allFlights = flightService.getAllFlights();
        assertTrue(allFlights.contains(newFlight));
    }

    @Test
    void testAddFlightWithNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.addFlight(null);
        });
    }

    @Test
    void testAddDuplicateFlight() {
        Flight duplicate = new Flight("AA101", "Boston", baseDateTime.plusDays(3), 20);
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.addFlight(duplicate);
        });
    }

    @Test
    void testSearchFlightsByDestination() {
        List<Flight> flights = flightService.searchFlights("New York", baseDateTime);
        
        assertEquals(2, flights.size());
        assertTrue(flights.stream().allMatch(f -> f.getDestination().equals("New York")));
        assertTrue(flights.stream().allMatch(f -> f.getDepartureTime().toLocalDate().equals(baseDateTime.toLocalDate())));
    }

    @Test
    void testSearchFlightsCaseInsensitive() {
        List<Flight> flights = flightService.searchFlights("new york", baseDateTime);
        
        assertEquals(2, flights.size());
    }

    @Test
    void testSearchFlightsOnDifferentDate() {
        List<Flight> flights = flightService.searchFlights("New York", baseDateTime.plusDays(1));
        
        assertEquals(0, flights.size());
    }

    @Test
    void testSearchFlightsNoResults() {
        List<Flight> flights = flightService.searchFlights("Paris", baseDateTime);
        
        assertEquals(0, flights.size());
    }

    @Test
    void testSearchFlightsWithNullDestination() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.searchFlights(null, baseDateTime);
        });
    }

    @Test
    void testSearchFlightsWithEmptyDestination() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.searchFlights("", baseDateTime);
        });
    }

    @Test
    void testSearchFlightsWithNullDate() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.searchFlights("New York", null);
        });
    }

    @Test
    void testSearchFlightsOnlyReturnsFlightsWithAvailableSeats() {
        // Book all seats on AA101
        Flight flight = flightService.getAllFlights().stream()
                .filter(f -> f.getFlightNumber().equals("AA101"))
                .findFirst()
                .orElseThrow();
        
        flightService.bookFlight("Test Customer", flight, 50);
        
        // Search should not return AA101 anymore
        List<Flight> flights = flightService.searchFlights("New York", baseDateTime);
        assertEquals(1, flights.size());
        assertEquals("AA102", flights.get(0).getFlightNumber());
    }

    @Test
    void testBookFlightSuccessfully() {
        Flight flight = flightService.getAllFlights().get(0);
        Reservation reservation = flightService.bookFlight("John Doe", flight, 5);
        
        assertNotNull(reservation);
        assertEquals("John Doe", reservation.getCustomerName());
        assertEquals(flight, reservation.getFlight());
        assertEquals(5, reservation.getSeatsBooked());
        assertEquals(45, flight.getAvailableSeats()); // 50 - 5 = 45
    }

    @Test
    void testBookFlightReducesAvailableSeats() {
        Flight flight = flightService.getAllFlights().get(0);
        int initialSeats = flight.getAvailableSeats();
        
        flightService.bookFlight("John Doe", flight, 10);
        
        assertEquals(initialSeats - 10, flight.getAvailableSeats());
    }

    @Test
    void testBookFlightAddsReservation() {
        Flight flight = flightService.getAllFlights().get(0);
        Reservation reservation = flightService.bookFlight("John Doe", flight, 5);
        
        List<Reservation> reservations = flightService.getAllReservations();
        assertTrue(reservations.contains(reservation));
    }

    @Test
    void testBookFlightWithNullCustomerName() {
        Flight flight = flightService.getAllFlights().get(0);
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight(null, flight, 5);
        });
    }

    @Test
    void testBookFlightWithEmptyCustomerName() {
        Flight flight = flightService.getAllFlights().get(0);
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("", flight, 5);
        });
    }

    @Test
    void testBookFlightWithNullFlight() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("John Doe", null, 5);
        });
    }

    @Test
    void testBookFlightWithZeroSeats() {
        Flight flight = flightService.getAllFlights().get(0);
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("John Doe", flight, 0);
        });
    }

    @Test
    void testBookFlightWithNegativeSeats() {
        Flight flight = flightService.getAllFlights().get(0);
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("John Doe", flight, -1);
        });
    }

    @Test
    void testBookFlightMoreSeatsThanAvailable() {
        Flight flight = flightService.getAllFlights().get(0);
        int availableSeats = flight.getAvailableSeats();
        
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("John Doe", flight, availableSeats + 1);
        });
        
        // Ensure seats were not reduced
        assertEquals(availableSeats, flight.getAvailableSeats());
    }

    @Test
    void testBookFlightExactAvailableSeats() {
        Flight flight = flightService.getAllFlights().get(0);
        int availableSeats = flight.getAvailableSeats();
        
        Reservation reservation = flightService.bookFlight("John Doe", flight, availableSeats);
        
        assertNotNull(reservation);
        assertEquals(0, flight.getAvailableSeats());
    }

    @Test
    void testBookFlightPreventsNegativeSeats() {
        Flight flight = flightService.getAllFlights().get(0);
        int availableSeats = flight.getAvailableSeats();
        
        // First booking
        flightService.bookFlight("John Doe", flight, availableSeats - 5);
        
        // Try to book more than remaining
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("Jane Doe", flight, 10);
        });
    }

    @Test
    void testBookFlightWithFlightNotInSystem() {
        Flight externalFlight = new Flight("EX999", "Paris", baseDateTime, 100);
        
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("John Doe", externalFlight, 5);
        });
    }

    @Test
    void testGetReservationsByCustomer() {
        Flight flight1 = flightService.getAllFlights().get(0);
        Flight flight2 = flightService.getAllFlights().get(1);
        
        flightService.bookFlight("John Doe", flight1, 5);
        flightService.bookFlight("John Doe", flight2, 3);
        flightService.bookFlight("Jane Doe", flight1, 2);
        
        List<Reservation> johnReservations = flightService.getReservationsByCustomer("John Doe");
        assertEquals(2, johnReservations.size());
        assertTrue(johnReservations.stream().allMatch(r -> r.getCustomerName().equals("John Doe")));
    }

    @Test
    void testGetReservationsByCustomerCaseInsensitive() {
        Flight flight = flightService.getAllFlights().get(0);
        flightService.bookFlight("John Doe", flight, 5);
        
        List<Reservation> reservations = flightService.getReservationsByCustomer("john doe");
        assertEquals(1, reservations.size());
    }

    @Test
    void testGetReservationsByCustomerNoReservations() {
        List<Reservation> reservations = flightService.getReservationsByCustomer("Non Existent");
        assertTrue(reservations.isEmpty());
    }

    @Test
    void testGetReservationsByCustomerWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.getReservationsByCustomer(null);
        });
    }

    @Test
    void testMultipleBookingsOnSameFlight() {
        Flight flight = flightService.getAllFlights().get(0);
        int initialSeats = flight.getAvailableSeats();
        
        flightService.bookFlight("Customer 1", flight, 10);
        flightService.bookFlight("Customer 2", flight, 15);
        flightService.bookFlight("Customer 3", flight, 5);
        
        assertEquals(initialSeats - 30, flight.getAvailableSeats());
        assertEquals(3, flightService.getAllReservations().size());
    }

    @Test
    void testSearchFlightsReturnsSortedByDepartureTime() {
        List<Flight> flights = flightService.searchFlights("New York", baseDateTime);
        
        assertTrue(flights.size() >= 2);
        for (int i = 0; i < flights.size() - 1; i++) {
            assertTrue(flights.get(i).getDepartureTime().isBefore(flights.get(i + 1).getDepartureTime()) ||
                       flights.get(i).getDepartureTime().equals(flights.get(i + 1).getDepartureTime()));
        }
    }
}


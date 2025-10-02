package com.example.railway.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Booking Entity Tests")
class BookingTest {

    @Test
    @DisplayName("Default constructor sets bookingDate and allows setters")
    void defaultConstructor() {
        Booking b = new Booking();
        assertNotNull(b.getBookingDate());
        b.setStatus(Booking.Status.BOOKED);
        assertEquals(Booking.Status.BOOKED, b.getStatus());
    }

    @Test
    @DisplayName("Parameterized constructor sets fields correctly")
    void parameterizedConstructor() {
        Train t = new Train("A","S","D", 5);
        Passenger p = new Passenger("P", 20, "M");
        User u = new User();
        u.setId(1L);
        u.setName("Test User");
        u.setEmail("test@example.com");
        u.setRole("ROLE_USER");
        
        Booking b = new Booking(t, p, u, Booking.Status.WAITING);
        assertEquals(t, b.getTrain());
        assertEquals(p, b.getPassenger());
        assertEquals(u, b.getUser());
        assertEquals(Booking.Status.WAITING, b.getStatus());
        assertNotNull(b.getBookingDate());
    }
}

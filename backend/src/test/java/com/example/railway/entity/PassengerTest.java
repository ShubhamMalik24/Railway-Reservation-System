package com.example.railway.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Passenger Entity Tests")
class PassengerTest {

    @Test
    @DisplayName("Default and parameterized constructors work")
    void constructors() {
        Passenger p1 = new Passenger();
        assertNull(p1.getId());

        Passenger p2 = new Passenger("Alice", 30, "F");
        assertEquals("Alice", p2.getName());
        assertEquals(30, p2.getAge());
        assertEquals("F", p2.getGender());
    }
}

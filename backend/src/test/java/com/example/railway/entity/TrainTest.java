package com.example.railway.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Train Entity Tests")
class TrainTest {

    private Train train;

    @BeforeEach
    void setUp() {
        train = new Train();
    }

    @Test
    @DisplayName("Should create train with default constructor")
    void shouldCreateTrainWithDefaultConstructor() {
        assertNotNull(train);
        assertNull(train.getId());
        assertNull(train.getName());
        assertNull(train.getSource());
        assertNull(train.getDestination());
        assertEquals(0, train.getSeatsAvailable());
    }

    @Test
    @DisplayName("Should create train with parameterized constructor")
    void shouldCreateTrainWithParameterizedConstructor() {
        // Given
        String name = "Shatabdi Express";
        String source = "Delhi";
        String destination = "Agra";
        int seatsAvailable = 20;

        // When
        Train parameterizedTrain = new Train(name, source, destination, seatsAvailable);

        // Then
        assertNotNull(parameterizedTrain);
        assertEquals(name, parameterizedTrain.getName());
        assertEquals(source, parameterizedTrain.getSource());
        assertEquals(destination, parameterizedTrain.getDestination());
        assertEquals(seatsAvailable, parameterizedTrain.getSeatsAvailable());
    }

    @Test
    @DisplayName("Should set and get train properties correctly")
    void shouldSetAndGetTrainProperties() {
        // Given
        Long expectedId = 1L;
        String expectedName = "Rajdhani Express";
        String expectedSource = "Mumbai";
        String expectedDestination = "Delhi";
        int expectedSeats = 15;

        // When
        train.setId(expectedId);
        train.setName(expectedName);
        train.setSource(expectedSource);
        train.setDestination(expectedDestination);
        train.setSeatsAvailable(expectedSeats);

        // Then
        assertEquals(expectedId, train.getId());
        assertEquals(expectedName, train.getName());
        assertEquals(expectedSource, train.getSource());
        assertEquals(expectedDestination, train.getDestination());
        assertEquals(expectedSeats, train.getSeatsAvailable());
    }

    @Test
    @DisplayName("Should handle zero seats available")
    void shouldHandleZeroSeatsAvailable() {
        // When
        train.setSeatsAvailable(0);

        // Then
        assertEquals(0, train.getSeatsAvailable());
    }

    @Test
    @DisplayName("Should handle negative seats available")
    void shouldHandleNegativeSeatsAvailable() {
        // When
        train.setSeatsAvailable(-5);

        // Then
        assertEquals(-5, train.getSeatsAvailable());
    }

    @Test
    @DisplayName("Should handle large number of seats")
    void shouldHandleLargeNumberOfSeats() {
        // Given
        int largeSeats = 1000;

        // When
        train.setSeatsAvailable(largeSeats);

        // Then
        assertEquals(largeSeats, train.getSeatsAvailable());
    }
}

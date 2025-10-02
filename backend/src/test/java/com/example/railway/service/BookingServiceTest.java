package com.example.railway.service;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Passenger;
import com.example.railway.entity.Train;
import com.example.railway.entity.User;
import com.example.railway.repository.BookingRepository;
import com.example.railway.repository.PassengerRepository;
import com.example.railway.repository.TrainRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("BookingService Unit Tests")
class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private TrainRepository trainRepository;
    @Mock private PassengerRepository passengerRepository;
    @Mock private UserContextService userContextService;

    @InjectMocks private BookingService bookingService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Book by IDs reduces seats when available, otherwise waiting")
    void bookByIds_ok() {
        Train t = new Train("T","S","D", 1);
        t.setId(1L);
        Passenger p = new Passenger("P", 18, "M");
        p.setId(2L);

        when(trainRepository.findById(1L)).thenReturn(Optional.of(t));
        when(passengerRepository.findById(2L)).thenReturn(Optional.of(p));
        when(bookingRepository.findByPassengerAndTrain(p, t)).thenReturn(Optional.empty());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking b1 = bookingService.bookByIds(1L, 2L);
        assertEquals(Booking.Status.BOOKED, b1.getStatus());
        assertEquals(0, t.getSeatsAvailable());

        // next booking should go to waiting
        when(bookingRepository.findByPassengerAndTrain(p, t)).thenReturn(Optional.empty());
        Booking b2 = bookingService.bookByIds(1L, 2L);
        assertEquals(Booking.Status.WAITING, b2.getStatus());
    }

    @Test
    @DisplayName("Cancel promotes waiting or frees seat")
    void cancel_ok() {
        Train t = new Train("T","S","D", 0);
        t.setId(1L);
        Passenger p = new Passenger("P", 18, "M");
        p.setId(2L);

        User testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setRole("ROLE_USER");

        Booking booked = new Booking(t, p, testUser, Booking.Status.BOOKED);
        booked.setId(10L);

        // Mock UserContextService behavior
        when(userContextService.getCurrentUser()).thenReturn(testUser);
        when(userContextService.isCurrentUserAdmin()).thenReturn(false);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booked));
        when(bookingRepository.findFirstByTrainAndStatusOrderByBookingDateAsc(t, Booking.Status.WAITING))
                .thenReturn(Optional.empty());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));
        when(trainRepository.save(any(Train.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking result = bookingService.cancel(10L);
        assertEquals(Booking.Status.CANCELLED, result.getStatus());
        assertEquals(1, t.getSeatsAvailable());
    }
}

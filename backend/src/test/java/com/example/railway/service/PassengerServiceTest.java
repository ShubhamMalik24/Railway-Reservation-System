package com.example.railway.service;

import com.example.railway.entity.Passenger;
import com.example.railway.repository.PassengerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("PassengerService Unit Tests")
class PassengerServiceTest {

    @Mock
    private PassengerRepository passengerRepository;

    @InjectMocks
    private PassengerService passengerService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("List returns all passengers")
    void list_ok() {
        when(passengerRepository.findAll()).thenReturn(Arrays.asList(new Passenger(), new Passenger()));
        List<Passenger> list = passengerService.list();
        assertEquals(2, list.size());
    }

    @Test
    @DisplayName("Add saves passenger")
    void add_ok() {
        Passenger p = new Passenger("Alice", 22, "F");
        when(passengerRepository.save(any(Passenger.class))).thenAnswer(inv -> inv.getArgument(0));
        Passenger saved = passengerService.add(p);
        assertEquals("Alice", saved.getName());
    }

    @Test
    @DisplayName("Get finds passenger or throws")
    void get_ok() {
        Passenger p = new Passenger("Bob", 30, "M");
        p.setId(1L);
        when(passengerRepository.findById(1L)).thenReturn(Optional.of(p));
        assertEquals(1L, passengerService.get(1L).getId());
        when(passengerRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> passengerService.get(2L));
    }

    @Test
    @DisplayName("Delete checks existence")
    void delete_ok() {
        when(passengerRepository.existsById(1L)).thenReturn(true);
        passengerService.delete(1L);
        verify(passengerRepository).deleteById(1L);

        when(passengerRepository.existsById(2L)).thenReturn(false);
        assertThrows(RuntimeException.class, () -> passengerService.delete(2L));
    }
}

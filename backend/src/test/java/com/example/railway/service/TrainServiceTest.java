package com.example.railway.service;

import com.example.railway.entity.Train;
import com.example.railway.repository.TrainRepository;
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
import static org.mockito.Mockito.*;

@DisplayName("TrainService Unit Tests")
class TrainServiceTest {

    @Mock
    private TrainRepository trainRepository;

    @InjectMocks
    private TrainService trainService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("List returns all trains")
    void list_ok() {
        when(trainRepository.findAll()).thenReturn(Arrays.asList(new Train(), new Train()));
        List<Train> result = trainService.list();
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("Get returns train by id or throws")
    void get_ok() {
        Train t = new Train();
        t.setId(1L);
        when(trainRepository.findById(1L)).thenReturn(Optional.of(t));
        assertEquals(1L, trainService.get(1L).getId());
        when(trainRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> trainService.get(2L));
    }

    @Test
    @DisplayName("Book seat decrements seats or throws when none")
    void bookSeat_ok() {
        Train t = new Train("A","S","D", 2);
        t.setId(10L);
        when(trainRepository.findById(10L)).thenReturn(Optional.of(t));
        when(trainRepository.save(any(Train.class))).thenAnswer(inv -> inv.getArgument(0));
        Train updated = trainService.bookSeat(10L);
        assertEquals(1, updated.getSeatsAvailable());

        t.setSeatsAvailable(0);
        when(trainRepository.findById(10L)).thenReturn(Optional.of(t));
        assertThrows(RuntimeException.class, () -> trainService.bookSeat(10L));
    }
}

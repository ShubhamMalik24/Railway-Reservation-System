package com.example.railway.repository;

import com.example.railway.entity.Train;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class TrainRepositoryTest {

    @Autowired
    private TrainRepository trainRepository;

    @Test
    @DisplayName("Custom queries work as expected")
    void queries_ok() {
        trainRepository.save(new Train("A", "S1", "D1", 5));
        trainRepository.save(new Train("B", "S1", "D1", 0));
        trainRepository.save(new Train("Express Alpha", "S2", "D2", 3));

        List<Train> byRoute = trainRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase("s1", "d1");
        assertEquals(2, byRoute.size());

        List<Train> available = trainRepository.findBySeatsAvailableGreaterThan(0);
        assertEquals(2, available.size());

        List<Train> byName = trainRepository.findByNameContainingIgnoreCase("alpha");
        assertEquals(1, byName.size());
        assertEquals("Express Alpha", byName.get(0).getName());
    }
}

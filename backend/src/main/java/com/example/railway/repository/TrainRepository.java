package com.example.railway.repository;

import com.example.railway.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainRepository extends JpaRepository<Train, Long> {

    
    List<Train> findBySourceAndDestination(String source, String destination);

    
    List<Train> findBySeatsAvailableGreaterThan(int seats);

    
    List<Train> findByNameContainingIgnoreCase(String name);

    
    List<Train> findBySourceIgnoreCaseAndDestinationIgnoreCase(String source, String destination);
}

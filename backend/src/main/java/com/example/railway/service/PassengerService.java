package com.example.railway.service;

import com.example.railway.entity.Passenger;
import com.example.railway.repository.PassengerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PassengerService {

    private final PassengerRepository passengerRepository;

    public PassengerService(PassengerRepository passengerRepository) {
        this.passengerRepository = passengerRepository;
    }

    public List<Passenger> list() {
        return passengerRepository.findAll();
    }

    @Transactional
    public Passenger add(Passenger p) {
        return passengerRepository.save(p);
    }

    public Passenger get(Long id) {
        return passengerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Passenger not found with ID " + id));
    }

    @Transactional
    public void delete(Long id) {
        if (!passengerRepository.existsById(id)) {
            throw new RuntimeException("Passenger not found with ID " + id);
        }
        passengerRepository.deleteById(id);
    }
}

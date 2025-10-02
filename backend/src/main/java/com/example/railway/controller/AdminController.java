package com.example.railway.controller;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Train;
import com.example.railway.entity.User;
import com.example.railway.repository.BookingRepository;
import com.example.railway.repository.TrainRepository;
import com.example.railway.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private TrainRepository trainRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    // ----------------- Train Management -----------------

    @PostMapping(value = "/trains", consumes = "application/json", produces = "application/json")
    @Transactional
    public ResponseEntity<?> addTrain(@RequestBody Train train) {
        try {
            // Validate input
            if (train.getName() == null || train.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Train name is required");
            }
            if (train.getSource() == null || train.getSource().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Source is required");
            }
            if (train.getDestination() == null || train.getDestination().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Destination is required");
            }
            if (train.getSeatsAvailable() < 0) {
                return ResponseEntity.badRequest().body("Seats available cannot be negative");
            }
            
            // Trim whitespace
            train.setName(train.getName().trim());
            train.setSource(train.getSource().trim());
            train.setDestination(train.getDestination().trim());
            
            Train savedTrain = trainRepository.save(train);
            return ResponseEntity.ok(savedTrain);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Failed to add train: " + e.getMessage());
        }
    }

    @PutMapping("/trains/{id}")
    @Transactional
    public ResponseEntity<?> updateTrain(@PathVariable Long id, @RequestBody Train updatedTrain) {
        Optional<Train> trainOpt = trainRepository.findById(id);
        if (trainOpt.isPresent()) {
            Train train = trainOpt.get();
            train.setName(updatedTrain.getName());
            train.setSource(updatedTrain.getSource());
            train.setDestination(updatedTrain.getDestination());
            train.setSeatsAvailable(updatedTrain.getSeatsAvailable());

            return ResponseEntity.ok(trainRepository.save(train));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/trains/{id}")
    @Transactional
    public ResponseEntity<?> deleteTrain(@PathVariable Long id) {
        if (trainRepository.existsById(id)) {
            trainRepository.deleteById(id);
            return ResponseEntity.ok("Train deleted successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/trains")
    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    // ----------------- User Management -----------------

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @DeleteMapping("/users/{id}")
    @Transactional
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.ok("User deleted successfully");
        }
        return ResponseEntity.notFound().build();
    }

    // ----------------- Booking Management -----------------

    @GetMapping("/bookings")
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}

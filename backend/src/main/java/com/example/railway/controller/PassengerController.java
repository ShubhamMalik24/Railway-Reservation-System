package com.example.railway.controller;

import com.example.railway.entity.Passenger;
import com.example.railway.service.PassengerService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
@CrossOrigin(origins = "*") // allow frontend
public class PassengerController {

    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @GetMapping
    public List<Passenger> list() {
        return passengerService.list();
    }

    @PostMapping(consumes = "application/json", produces = "application/json")
    @Transactional
    public ResponseEntity<?> add(@RequestBody Passenger p) {
        try {
            // Validate input
            if (p.getName() == null || p.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Passenger name is required");
            }
            if (p.getAge() <= 0) {
                return ResponseEntity.badRequest().body("Age must be positive");
            }
            if (p.getGender() == null || p.getGender().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Gender is required");
            }
            
            Passenger savedPassenger = passengerService.add(p);
            return ResponseEntity.ok(savedPassenger);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Failed to add passenger: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Passenger get(@PathVariable Long id) {
        return passengerService.get(id);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void delete(@PathVariable Long id) {
        passengerService.delete(id);
    }
}

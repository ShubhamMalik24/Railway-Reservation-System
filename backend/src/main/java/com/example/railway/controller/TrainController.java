package com.example.railway.controller;

import com.example.railway.entity.Train;
import com.example.railway.service.TrainService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/trains")
public class TrainController {

    private final TrainService trainService;

    public TrainController(TrainService trainService) {
        this.trainService = trainService;
    }

    

    @GetMapping
    public ResponseEntity<List<Train>> list() {
        return ResponseEntity.ok(trainService.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Train> get(@PathVariable Long id) {
        return ResponseEntity.ok(trainService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Train> add(@RequestBody Train train) {
        return ResponseEntity.ok(trainService.add(train));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Train> update(@PathVariable Long id, @RequestBody Train train) {
        return ResponseEntity.ok(trainService.update(id, train));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        trainService.delete(id);
        return ResponseEntity.ok("Train deleted successfully.");
    }

    

    @GetMapping("/search")
    public ResponseEntity<List<Train>> search(
            @RequestParam String source,
            @RequestParam String destination) {
        return ResponseEntity.ok(trainService.search(source, destination));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<List<Train>> searchByName(@PathVariable String name) {
        return ResponseEntity.ok(trainService.searchByName(name));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Train>> availableTrains() {
        return ResponseEntity.ok(trainService.availableTrains());
    }

    

    
    @PostMapping("/{id}/book")
    public ResponseEntity<Train> bookSeat(@PathVariable Long id) {
        return ResponseEntity.ok(trainService.bookSeat(id));
    }
}

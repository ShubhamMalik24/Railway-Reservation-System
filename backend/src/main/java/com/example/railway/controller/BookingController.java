package com.example.railway.controller;

import com.example.railway.dto.BookingRequest;
import com.example.railway.entity.Booking;
import com.example.railway.entity.Passenger;
import com.example.railway.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    
    @GetMapping("/bookings")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> list() {
        try {
            // Service layer handles user-specific filtering
            List<Booking> bookings = bookingService.list();
            return ResponseEntity.ok(bookings);
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("Failed to retrieve bookings: " + ex.getMessage());
        }
    }

    @GetMapping("/users/{userId}/bookings")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or #userId == authentication.principal.id")
    public ResponseEntity<List<Booking>> getUserBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.getUserBookings(userId));
    }

    
    @PostMapping("/bookings")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_ADMIN')")
    @Transactional
    public ResponseEntity<?> bookByIds(@RequestBody BookingRequest req) {
        try {
            Booking booking = bookingService.bookByIds(req.getTrainId(), req.getPassengerId());
            return ResponseEntity.ok(booking);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    
    @PostMapping("/bookings/book/{trainId}")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_ADMIN')")
    @Transactional
    public ResponseEntity<?> bookWithPassenger(@PathVariable Long trainId, @RequestBody Passenger passenger) {
        try {
            return ResponseEntity.ok(bookingService.bookWithNewPassenger(trainId, passenger));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    
    @DeleteMapping("/bookings/{bookingId}")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_ADMIN')")
    @Transactional
    public ResponseEntity<?> deleteCancel(@PathVariable Long bookingId) {
        try {
            return ResponseEntity.ok(bookingService.cancel(bookingId));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    
    @PostMapping("/bookings/cancel/{bookingId}")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_ADMIN')")
    @Transactional
    public ResponseEntity<?> postCancel(@PathVariable Long bookingId) {
        try {
            return ResponseEntity.ok(bookingService.cancel(bookingId));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    
    @GetMapping("/bookings/waitinglist")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<Booking>> waitingList() {
        return ResponseEntity.ok(bookingService.waitingList());
    }

    
    @GetMapping("/waitinglist")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<Booking>> waitingListAlias() {
        return ResponseEntity.ok(bookingService.waitingList());
    }
}

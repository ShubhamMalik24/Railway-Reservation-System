package com.example.railway.repository;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Train;
import com.example.railway.entity.Passenger;
import com.example.railway.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Existing
    List<Booking> findByTrain(Train train);
    List<Booking> findByPassenger(Passenger passenger);
    Optional<Booking> findByPassengerAndTrain(Passenger passenger, Train train);
    List<Booking> findByTrainAndStatus(Train train, Booking.Status status);

    // NEW: earliest person on waiting list for a train
    Optional<Booking> findFirstByTrainAndStatusOrderByBookingDateAsc(Train train, Booking.Status status);
    
    // User-specific queries
    List<Booking> findByUser(User user);
    List<Booking> findByUserId(Long userId);
    
    // Find orphaned booking IDs (bookings with null or invalid user)
    @Query(value = "SELECT id FROM booking WHERE user_id = 0 OR user_id IS NULL OR user_id NOT IN (SELECT id FROM users)", nativeQuery = true)
    List<Long> findOrphanedBookingIds();
    
    // Update orphaned bookings to assign them to a specific user
    @Query(value = "UPDATE booking SET user_id = ?1 WHERE user_id = 0 OR user_id IS NULL OR user_id NOT IN (SELECT id FROM users)", nativeQuery = true)
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    int updateOrphanedBookings(Long userId);
}

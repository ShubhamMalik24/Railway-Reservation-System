package com.example.railway.service;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Passenger;
import com.example.railway.entity.Train;
import com.example.railway.entity.User;
import com.example.railway.repository.BookingRepository;
import com.example.railway.repository.PassengerRepository;
import com.example.railway.repository.TrainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TrainRepository trainRepository;
    private final PassengerRepository passengerRepository;
    
    @Autowired
    private UserContextService userContextService;

    public BookingService(BookingRepository bookingRepository,
                          TrainRepository trainRepository,
                          PassengerRepository passengerRepository) {
        this.bookingRepository = bookingRepository;
        this.trainRepository = trainRepository;
        this.passengerRepository = passengerRepository;
    }

    // ===== Queries =====
    public List<Booking> list() {
        // Only admins can see all bookings, users see only their own
        try {
            User currentUser = userContextService.getCurrentUser();
            
            if (userContextService.isCurrentUserAdmin()) {
                List<Booking> allBookings = bookingRepository.findAll();
                System.out.println("✅ Admin viewing all bookings: " + allBookings.size() + " found");
                return allBookings;
            } else {
                List<Booking> userBookings = bookingRepository.findByUser(currentUser);
                System.out.println("✅ User " + currentUser.getEmail() + " viewing bookings: " + userBookings.size() + " found");
                return userBookings;
            }
        } catch (Exception e) {
            System.err.println("❌ Error getting bookings: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception to prevent transaction rollback
            return java.util.Collections.emptyList();
        }
    }

    public List<Booking> waitingList() {
        // get all WAITING bookings - admins see all, users see only their own
        User currentUser = userContextService.getCurrentUser();
        if (userContextService.isCurrentUserAdmin()) {
            return bookingRepository.findAll().stream()
                    .filter(b -> b.getStatus() == Booking.Status.WAITING)
                    .toList();
        } else {
            return bookingRepository.findByUser(currentUser).stream()
                    .filter(b -> b.getStatus() == Booking.Status.WAITING)
                    .toList();
        }
    }

    public List<Booking> getUserBookings(Long userId) {
        // Only admins or the user themselves can access user bookings
        if (!userContextService.canAccessUserResource(userId)) {
            throw new RuntimeException("Access denied: Cannot view bookings for this user");
        }
        
        return bookingRepository.findByUserId(userId);
    }

    // ===== Book by IDs (passenger already exists) =====
    @Transactional
    public Booking bookByIds(Long trainId, Long passengerId) {
        try {
            User currentUser = userContextService.getCurrentUser();
            System.out.println("ℹ️ Booking request: Train ID " + trainId + ", Passenger ID " + passengerId + " by user " + currentUser.getEmail());
            
            Train train = trainRepository.findById(trainId)
                    .orElseThrow(() -> new RuntimeException("Train not found: " + trainId));

            Passenger passenger = passengerRepository.findById(passengerId)
                    .orElseThrow(() -> new RuntimeException("Passenger not found: " + passengerId));

            // prevent duplicate booking for same passenger & train
            if (bookingRepository.findByPassengerAndTrain(passenger, train).isPresent()) {
                throw new RuntimeException("Passenger already has a booking for this train.");
            }

            Booking booking = new Booking();
            booking.setTrain(train);
            booking.setPassenger(passenger);
            booking.setUser(currentUser);

            if (train.getSeatsAvailable() > 0) {
                booking.setStatus(Booking.Status.BOOKED);
                train.setSeatsAvailable(train.getSeatsAvailable() - 1);
                trainRepository.save(train);
                System.out.println("✅ Booking confirmed for " + passenger.getName() + " on " + train.getName());
            } else {
                booking.setStatus(Booking.Status.WAITING);
                System.out.println("⏳ Booking added to waiting list for " + passenger.getName() + " on " + train.getName());
            }

            Booking savedBooking = bookingRepository.save(booking);
            System.out.println("✅ Booking saved with ID: " + savedBooking.getId() + ", Status: " + savedBooking.getStatus());
            return savedBooking;
        } catch (Exception e) {
            System.err.println("❌ Booking failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // ===== Book by creating a new passenger (legacy support) =====
    @Transactional
    public Booking bookWithNewPassenger(Long trainId, Passenger passengerPayload) {
        User currentUser = userContextService.getCurrentUser();
        
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new RuntimeException("Train not found: " + trainId));

        // Save new passenger (cascade also works, but explicit is clearer)
        Passenger passenger = passengerRepository.save(passengerPayload);

        // prevent duplicates (unlikely for new passenger, still safe)
        if (bookingRepository.findByPassengerAndTrain(passenger, train).isPresent()) {
            throw new RuntimeException("Passenger already has a booking for this train.");
        }

        Booking booking = new Booking(train, passenger, currentUser,
                train.getSeatsAvailable() > 0 ? Booking.Status.BOOKED : Booking.Status.WAITING);

        if (booking.getStatus() == Booking.Status.BOOKED) {
            train.setSeatsAvailable(train.getSeatsAvailable() - 1);
            trainRepository.save(train);
        }

        return bookingRepository.save(booking);
    }

    // ===== Cancel booking (supports promotion) =====
    @Transactional
    public Booking cancel(Long bookingId) {
        User currentUser = userContextService.getCurrentUser();
        
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        // Check if user can cancel this booking (only admin or booking owner)
        if (!userContextService.isCurrentUserAdmin() && !booking.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied: You can only cancel your own bookings");
        }

        Train train = booking.getTrain();
        Booking.Status oldStatus = booking.getStatus();     // <-- capture before changing
        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);

        if (oldStatus == Booking.Status.BOOKED) {
            // promote earliest WAITING if any
            bookingRepository.findFirstByTrainAndStatusOrderByBookingDateAsc(
                            train, Booking.Status.WAITING)
                    .ifPresentOrElse(waiting -> {
                        waiting.setStatus(Booking.Status.BOOKED);
                        bookingRepository.save(waiting);
                    }, () -> {
                        // nobody waiting -> free the seat
                        train.setSeatsAvailable(train.getSeatsAvailable() + 1);
                        trainRepository.save(train);
                    });
        }

        return booking;
    }
}

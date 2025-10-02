package com.example.railway;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.railway.entity.Train;
import com.example.railway.entity.User;
import com.example.railway.repository.TrainRepository;
import com.example.railway.repository.UserRepository;
import com.example.railway.repository.PassengerRepository;
import com.example.railway.repository.BookingRepository;

import java.util.List;

@SpringBootApplication
public class RailwayApplication {
    public static void main(String[] args) {
        SpringApplication.run(RailwayApplication.class, args);
    }

    // ✅ Preload trains and admin user on startup
    @Bean
    CommandLineRunner initDatabase(TrainRepository trainRepository, UserRepository userRepository, 
                                 PassengerRepository passengerRepository, BookingRepository bookingRepository,
                                 PasswordEncoder passwordEncoder) {
        return args -> {
            // Create default admin user if not exists
            if (userRepository.findByEmail("admin@railway.com").isEmpty()) {
                User admin = new User();
                admin.setName("Admin User");
                admin.setEmail("admin@railway.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);
                System.out.println("✅ Default admin user created: admin@railway.com / admin123");
            }
            
            // Create default regular user if not exists
            if (userRepository.findByEmail("user@railway.com").isEmpty()) {
                User user = new User();
                user.setName("Test User");
                user.setEmail("user@railway.com");
                user.setPassword(passwordEncoder.encode("user123"));
                user.setRole("ROLE_USER");
                userRepository.save(user);
                System.out.println("✅ Default regular user created: user@railway.com / user123");
            }
            
            // Create default trains if not exists
            if (trainRepository.count() == 0) {
                trainRepository.save(new Train("Shatabdi Express", "Delhi", "Agra", 20));
                trainRepository.save(new Train("Rajdhani Express", "Mumbai", "Delhi", 15));
                trainRepository.save(new Train("Duronto Express", "Kolkata", "Delhi", 10));
                trainRepository.save(new Train("Express", "Rajpura", "Loharu", 5));
                System.out.println("✅ Default trains created");
            }
            
            // Fix orphaned bookings (assign them to admin user)
            User adminUser = userRepository.findByEmail("admin@railway.com").orElse(null);
            if (adminUser != null) {
                List<Long> orphanedBookingIds = bookingRepository.findOrphanedBookingIds();
                if (!orphanedBookingIds.isEmpty()) {
                    System.out.println("🔧 Found " + orphanedBookingIds.size() + " orphaned bookings, assigning to admin user...");
                    int updatedCount = bookingRepository.updateOrphanedBookings(adminUser.getId());
                    System.out.println("✅ Fixed " + updatedCount + " orphaned bookings");
                }
            }
        };
    }
}


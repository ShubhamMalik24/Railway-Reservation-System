package com.example.railway.config;

import com.example.railway.entity.User;
import com.example.railway.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if not exists
        if (!userRepository.existsByEmail("admin@railway.com")) {
            User admin = new User();
            admin.setName("System Administrator");
            admin.setEmail("admin@railway.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            userRepository.save(admin);
            System.out.println("✅ Default admin user created: admin@railway.com / admin123");
        }

        // Create default regular user if not exists
        if (!userRepository.existsByEmail("user@railway.com")) {
            User user = new User();
            user.setName("Test User");
            user.setEmail("user@railway.com");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setRole("ROLE_USER");
            userRepository.save(user);
            System.out.println("✅ Default user created: user@railway.com / user123");
        }
    }
}

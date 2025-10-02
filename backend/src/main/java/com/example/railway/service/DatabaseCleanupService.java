package com.example.railway.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(1) // Execute early in the startup process
public class DatabaseCleanupService implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            // Fix invalid booking statuses from old payment system
            System.out.println("🧹 Cleaning up invalid booking statuses...");
            
            // Count invalid statuses first
            Integer invalidCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM booking WHERE status NOT IN ('BOOKED', 'WAITING', 'CANCELLED')", 
                Integer.class
            );
            
            if (invalidCount != null && invalidCount > 0) {
                System.out.println("📊 Found " + invalidCount + " bookings with invalid statuses");
                
                // Update invalid statuses to CANCELLED
                int updatedRows = jdbcTemplate.update(
                    "UPDATE booking SET status = 'CANCELLED' WHERE status NOT IN ('BOOKED', 'WAITING', 'CANCELLED')"
                );
                
                System.out.println("✅ Updated " + updatedRows + " booking statuses to CANCELLED");
            } else {
                System.out.println("✅ No invalid booking statuses found");
            }
            
            // Show current status distribution
            jdbcTemplate.query(
                "SELECT status, COUNT(*) as count FROM booking GROUP BY status",
                (rs) -> {
                    String status = rs.getString("status");
                    int count = rs.getInt("count");
                    System.out.println("📋 Status '" + status + "': " + count + " bookings");
                }
            );
            
        } catch (Exception e) {
            System.err.println("❌ Database cleanup failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
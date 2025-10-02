package com.example.railway.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Entity Tests")
class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    @DisplayName("Should create user with default constructor")
    void shouldCreateUserWithDefaultConstructor() {
        assertNotNull(user);
        assertNull(user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
        assertNull(user.getRole());
    }

    @Test
    @DisplayName("Should set and get user properties correctly")
    void shouldSetAndGetUserProperties() {
        // Given
        Long expectedId = 1L;
        String expectedName = "John Doe";
        String expectedEmail = "john.doe@example.com";
        String expectedPassword = "password123";
        String expectedRole = "ROLE_USER";

        // When
        user.setId(expectedId);
        user.setName(expectedName);
        user.setEmail(expectedEmail);
        user.setPassword(expectedPassword);
        user.setRole(expectedRole);

        // Then
        assertEquals(expectedId, user.getId());
        assertEquals(expectedName, user.getName());
        assertEquals(expectedEmail, user.getEmail());
        assertEquals(expectedPassword, user.getPassword());
        assertEquals(expectedRole, user.getRole());
    }

    @Test
    @DisplayName("Should handle null values gracefully")
    void shouldHandleNullValues() {
        // When
        user.setName(null);
        user.setEmail(null);
        user.setPassword(null);
        user.setRole(null);

        // Then
        assertNull(user.getName());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
        assertNull(user.getRole());
    }

    @Test
    @DisplayName("Should validate admin role")
    void shouldValidateAdminRole() {
        // Given
        String adminRole = "ROLE_ADMIN";

        // When
        user.setRole(adminRole);

        // Then
        assertEquals(adminRole, user.getRole());
        assertTrue(user.getRole().startsWith("ROLE_"));
    }

    @Test
    @DisplayName("Should validate user role")
    void shouldValidateUserRole() {
        // Given
        String userRole = "ROLE_USER";

        // When
        user.setRole(userRole);

        // Then
        assertEquals(userRole, user.getRole());
        assertTrue(user.getRole().startsWith("ROLE_"));
    }
}

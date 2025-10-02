package com.example.railway.service;

import com.example.railway.entity.User;
import com.example.railway.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Register user hashes password and sets default role")
    void registerUser_ok() {
        User input = new User();
        input.setName("Alice");
        input.setEmail("alice@example.com");
        input.setPassword("plain");

        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plain")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.registerUser(input);

        assertEquals("alice@example.com", saved.getEmail());
        assertEquals("hashed", saved.getPassword());
        assertEquals("ROLE_USER", saved.getRole());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("hashed", captor.getValue().getPassword());
    }

    @Test
    @DisplayName("Login user verifies password using encoder")
    void login_ok() {
        User u = new User();
        u.setEmail("bob@example.com");
        u.setPassword("hashed");
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);

        User loggedIn = userService.loginUser("bob@example.com", "secret");
        assertEquals("bob@example.com", loggedIn.getEmail());
    }

    @Test
    @DisplayName("Login throws when password mismatch")
    void login_badPassword() {
        User u = new User();
        u.setEmail("bob@example.com");
        u.setPassword("hashed");
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> userService.loginUser("bob@example.com", "wrong"));
    }
}

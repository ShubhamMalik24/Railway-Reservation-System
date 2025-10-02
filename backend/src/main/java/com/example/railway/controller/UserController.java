package com.example.railway.controller;

import com.example.railway.entity.User;
import com.example.railway.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")      // all user + auth endpoints live here
@CrossOrigin(origins = "*")        // allow cross-origin for auth endpoints
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // -------- Register --------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User saved = userService.registerUser(user);
            UserResponse dto = new UserResponse(saved.getId(), saved.getName(), saved.getEmail());
            return ResponseEntity.ok(new ApiResponse(true, "User registered successfully", dto));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Something went wrong"));
        }
    }

    // -------- Login --------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User body) {
        try {
            User loggedIn = userService.loginUser(body.getEmail(), body.getPassword());
            UserResponse dto = new UserResponse(loggedIn.getId(), loggedIn.getName(), loggedIn.getEmail());
            return ResponseEntity.ok(new ApiResponse(true, "Login successful", dto));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid credentials"));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Something went wrong"));
        }
    }

    // -------- Logout --------
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        try {
            // For stateless authentication, we don't need to do anything server-side
            // The client just needs to discard the token
            return ResponseEntity.ok(new ApiResponse(true, "Logout successful"));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Logout failed"));
        }
    }

    // -------- Get by ID --------
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.ok(new UserResponse(user.getId(), user.getName(), user.getEmail()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, "User not found"));
        }
    }

    // -------- Update --------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        try {
            User updated = userService.updateUser(id, userDetails);
            return ResponseEntity.ok(new UserResponse(updated.getId(), updated.getName(), updated.getEmail()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    // -------- Delete --------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(new ApiResponse(true, "User deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    // -------- DTOs (no password in responses) --------
    static class UserResponse {
        private Long id;
        private String name;
        private String email;

        public UserResponse(Long id, String name, String email) {
            this.id = id; this.name = name; this.email = email;
        }
        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
    }

    static class ApiResponse {
        private boolean success;
        private String message;
        private UserResponse user;

        public ApiResponse(boolean success, String message, UserResponse user) {
            this.success = success; this.message = message; this.user = user;
        }
        
        // Constructor for responses without user data
        public ApiResponse(boolean success, String message) {
            this.success = success; this.message = message; this.user = null;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public UserResponse getUser() { return user; }
    }
}

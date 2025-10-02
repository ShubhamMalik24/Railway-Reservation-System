package com.example.railway.service;

import com.example.railway.entity.User;
import com.example.railway.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class UserContextService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Get the currently authenticated user
     * @return User entity of the authenticated user
     * @throws RuntimeException if user is not authenticated or not found
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User is not authenticated");
        }

        Object principal = authentication.getPrincipal();
        String email;
        
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
    }

    /**
     * Check if the current user is an admin
     * @return true if current user has ROLE_ADMIN
     */
    public boolean isCurrentUserAdmin() {
        try {
            User user = getCurrentUser();
            return "ROLE_ADMIN".equals(user.getRole());
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Check if the current user can access a resource owned by the given user ID
     * @param resourceOwnerId ID of the user who owns the resource
     * @return true if current user is admin or owns the resource
     */
    public boolean canAccessUserResource(Long resourceOwnerId) {
        try {
            User currentUser = getCurrentUser();
            return isCurrentUserAdmin() || currentUser.getId().equals(resourceOwnerId);
        } catch (RuntimeException e) {
            return false;
        }
    }
}

package com.uber.user.controller;

import com.uber.user.dto.UpdateProfileRequest;
import com.uber.user.dto.UserProfileDTO;
import com.uber.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User Controller
 * REST API endpoints for user management operations.
 *
 * Base path: /api/users
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/users")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * GET /api/users/{id}
     * Retrieves a user profile by ID
     *
     * @param id the user ID
     * @return the user profile
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserProfileDTO> getUserById(@PathVariable Long id) {
        log.info("GET /api/users/{} - Fetching user profile", id);

        UserProfileDTO profile = userService.getProfileByUserId(id);

        log.info("Successfully retrieved user profile for id: {}", id);
        return ResponseEntity.ok(profile);
    }

    /**
     * PUT /api/users/{id}
     * Updates a user's profile
     *
     * @param id the user ID
     * @param request the update request
     * @return the updated user profile
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserProfileDTO> updateUserProfile(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProfileRequest request) {
        log.info("PUT /api/users/{} - Updating user profile", id);

        UserProfileDTO updatedProfile = userService.updateProfile(id, request);

        log.info("Successfully updated user profile for id: {}", id);
        return ResponseEntity.ok(updatedProfile);
    }

    /**
     * GET /api/users/profile
     * Retrieves user profile by query parameter (email or phone)
     *
     * @param email optional email parameter
     * @param phone optional phone parameter
     * @return the user profile
     */
    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getUserProfile(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone) {
        log.info("GET /api/users/profile - Fetching profile by email: {} or phone: {}", email, phone);

        if (email != null && !email.trim().isEmpty()) {
            UserProfileDTO profile = userService.findByEmail(email);
            log.info("Successfully retrieved user profile by email: {}", email);
            return ResponseEntity.ok(profile);
        } else if (phone != null && !phone.trim().isEmpty()) {
            UserProfileDTO profile = userService.findByPhone(phone);
            log.info("Successfully retrieved user profile by phone: {}", phone);
            return ResponseEntity.ok(profile);
        } else {
            throw new IllegalArgumentException("Either email or phone parameter is required");
        }
    }

    /**
     * GET /api/users/search
     * Searches for users by name, email, or phone
     *
     * @param q the search query
     * @return list of matching user profiles
     */
    @GetMapping("/search")
    public ResponseEntity<List<UserProfileDTO>> searchUsers(@RequestParam String q) {
        log.info("GET /api/users/search - Searching users with query: {}", q);

        List<UserProfileDTO> users = userService.searchUsers(q);

        log.info("Found {} users matching query: {}", users.size(), q);
        return ResponseEntity.ok(users);
    }

    /**
     * GET /api/users
     * Retrieves all users (use with pagination in production)
     *
     * @return list of all user profiles
     */
    @GetMapping
    public ResponseEntity<List<UserProfileDTO>> getAllUsers() {
        log.info("GET /api/users - Fetching all users");

        List<UserProfileDTO> users = userService.getAllUsers();

        log.info("Successfully retrieved {} users", users.size());
        return ResponseEntity.ok(users);
    }

    /**
     * GET /api/users/top-rated
     * Retrieves top-rated users
     *
     * @param minRating minimum rating threshold (default: 4.5)
     * @return list of top-rated user profiles
     */
    @GetMapping("/top-rated")
    public ResponseEntity<List<UserProfileDTO>> getTopRatedUsers(
            @RequestParam(defaultValue = "4.5") Double minRating) {
        log.info("GET /api/users/top-rated - Fetching users with minimum rating: {}", minRating);

        List<UserProfileDTO> users = userService.getTopRatedUsers(minRating);

        log.info("Found {} top-rated users", users.size());
        return ResponseEntity.ok(users);
    }

    /**
     * POST /api/users/{id}/rides/increment
     * Increments the total rides count for a user
     * (Internal endpoint, typically called by ride service)
     *
     * @param id the user ID
     * @return success response
     */
    @PostMapping("/{id}/rides/increment")
    public ResponseEntity<Void> incrementTotalRides(@PathVariable Long id) {
        log.info("POST /api/users/{}/rides/increment - Incrementing rides count", id);

        userService.incrementTotalRides(id);

        log.info("Successfully incremented rides count for user id: {}", id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * PUT /api/users/{id}/rating
     * Updates a user's rating
     * (Internal endpoint, typically called by rating service)
     *
     * @param id the user ID
     * @param rating the new rating value
     * @return success response
     */
    @PutMapping("/{id}/rating")
    public ResponseEntity<Void> updateUserRating(
            @PathVariable Long id,
            @RequestParam Double rating) {
        log.info("PUT /api/users/{}/rating - Updating rating to: {}", id, rating);

        userService.updateRating(id, rating);

        log.info("Successfully updated rating for user id: {}", id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}

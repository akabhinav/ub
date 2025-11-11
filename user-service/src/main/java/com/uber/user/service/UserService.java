package com.uber.user.service;

import com.uber.user.dto.UpdateProfileRequest;
import com.uber.user.dto.UserProfileDTO;
import com.uber.user.exception.DuplicateUserException;
import com.uber.user.exception.UserNotFoundException;
import com.uber.user.model.User;
import com.uber.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * User Service
 * Business logic layer for user management operations.
 *
 * Features:
 * - Redis caching for improved performance
 * - Transactional operations for data consistency
 * - Comprehensive error handling
 * - Input validation and business rules enforcement
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    /**
     * Retrieves a user by ID with caching
     *
     * @param id the user ID
     * @return the user entity
     * @throws UserNotFoundException if user not found
     */
    @Cacheable(value = "users", key = "#id")
    public User getUserById(Long id) {
        log.info("Fetching user with id: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("User ID must be a positive number");
        }

        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    /**
     * Retrieves user profile DTO by user ID with caching
     *
     * @param userId the user ID
     * @return the user profile DTO
     * @throws UserNotFoundException if user not found
     */
    @Cacheable(value = "userProfiles", key = "#userId")
    public UserProfileDTO getProfileByUserId(Long userId) {
        log.info("Fetching user profile for user id: {}", userId);

        User user = getUserById(userId);
        return UserProfileDTO.fromEntity(user);
    }

    /**
     * Updates a user's profile
     * Invalidates cache after successful update
     *
     * @param userId the user ID
     * @param request the update request containing new values
     * @return the updated user profile DTO
     * @throws UserNotFoundException if user not found
     * @throws DuplicateUserException if email or phone already exists
     */
    @Transactional
    @CacheEvict(value = {"users", "userProfiles"}, key = "#userId")
    public UserProfileDTO updateProfile(Long userId, UpdateProfileRequest request) {
        log.info("Updating profile for user id: {}", userId);

        if (request == null || !request.hasUpdates()) {
            throw new IllegalArgumentException("Update request must contain at least one field to update");
        }

        // Fetch existing user
        User user = getUserById(userId);

        // Validate email uniqueness if being updated
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateUserException("email", request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        // Validate phone uniqueness if being updated
        if (request.getPhone() != null && !request.getPhone().equals(user.getPhone())) {
            if (userRepository.existsByPhone(request.getPhone())) {
                throw new DuplicateUserException("phone", request.getPhone());
            }
            user.setPhone(request.getPhone());
        }

        // Update other fields
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getProfilePicture() != null) {
            user.setProfilePicture(request.getProfilePicture());
        }

        if (request.getDateOfBirth() != null) {
            user.setDateOfBirth(request.getDateOfBirth());
        }

        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }

        if (request.getPreferredLanguage() != null) {
            user.setPreferredLanguage(request.getPreferredLanguage());
        }

        if (request.getPreferredPaymentMethod() != null) {
            user.setPreferredPaymentMethod(request.getPreferredPaymentMethod());
        }

        // Save and return
        User updatedUser = userRepository.save(user);
        log.info("Successfully updated profile for user id: {}", userId);

        return UserProfileDTO.fromEntity(updatedUser);
    }

    /**
     * Searches for users by name, email, or phone
     *
     * @param searchTerm the search term
     * @return list of matching user profiles
     */
    public List<UserProfileDTO> searchUsers(String searchTerm) {
        log.info("Searching users with term: {}", searchTerm);

        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            throw new IllegalArgumentException("Search term cannot be empty");
        }

        List<User> users = userRepository.searchUsers(searchTerm.trim());
        log.info("Found {} users matching search term: {}", users.size(), searchTerm);

        return users.stream()
                .map(UserProfileDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Finds a user by email
     *
     * @param email the email address
     * @return the user profile DTO
     * @throws UserNotFoundException if user not found
     */
    public UserProfileDTO findByEmail(String email) {
        log.info("Finding user by email: {}", email);

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("email", email));

        return UserProfileDTO.fromEntity(user);
    }

    /**
     * Finds a user by phone number
     *
     * @param phone the phone number
     * @return the user profile DTO
     * @throws UserNotFoundException if user not found
     */
    public UserProfileDTO findByPhone(String phone) {
        log.info("Finding user by phone: {}", phone);

        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone cannot be empty");
        }

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new UserNotFoundException("phone", phone));

        return UserProfileDTO.fromEntity(user);
    }

    /**
     * Gets all users (use with caution, preferably with pagination in production)
     *
     * @return list of all user profiles
     */
    public List<UserProfileDTO> getAllUsers() {
        log.info("Fetching all users");

        List<User> users = userRepository.findAll();
        log.info("Found {} total users", users.size());

        return users.stream()
                .map(UserProfileDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Increments the total rides for a user
     * Used by ride service when a ride is completed
     *
     * @param userId the user ID
     */
    @Transactional
    @CacheEvict(value = {"users", "userProfiles"}, key = "#userId")
    public void incrementTotalRides(Long userId) {
        log.info("Incrementing total rides for user id: {}", userId);

        User user = getUserById(userId);
        user.incrementTotalRides();
        userRepository.save(user);

        log.info("Successfully incremented total rides for user id: {}", userId);
    }

    /**
     * Updates a user's rating
     * Used by rating service when a new rating is submitted
     *
     * @param userId the user ID
     * @param newRating the new rating value
     */
    @Transactional
    @CacheEvict(value = {"users", "userProfiles"}, key = "#userId")
    public void updateRating(Long userId, Double newRating) {
        log.info("Updating rating for user id: {} with new rating: {}", userId, newRating);

        if (newRating == null || newRating < 0.0 || newRating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 0.0 and 5.0");
        }

        User user = getUserById(userId);
        user.updateRating(newRating);
        userRepository.save(user);

        log.info("Successfully updated rating for user id: {}. New rating: {}", userId, user.getRating());
    }

    /**
     * Finds top-rated users
     *
     * @param minRating minimum rating threshold
     * @return list of top-rated user profiles
     */
    public List<UserProfileDTO> getTopRatedUsers(Double minRating) {
        log.info("Fetching top-rated users with minimum rating: {}", minRating);

        if (minRating == null || minRating < 0.0 || minRating > 5.0) {
            throw new IllegalArgumentException("Minimum rating must be between 0.0 and 5.0");
        }

        List<User> users = userRepository.findTopRatedUsers(minRating);
        log.info("Found {} top-rated users", users.size());

        return users.stream()
                .map(UserProfileDTO::fromEntity)
                .collect(Collectors.toList());
    }
}

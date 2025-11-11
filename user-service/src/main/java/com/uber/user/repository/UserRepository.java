package com.uber.user.repository;

import com.uber.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * User Repository
 * Data access layer for User entity operations.
 *
 * Provides custom query methods for user lookup and search functionality.
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by email address
     *
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds a user by phone number
     *
     * @param phone the phone number to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByPhone(String phone);

    /**
     * Checks if a user exists with the given email
     *
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Checks if a user exists with the given phone number
     *
     * @param phone the phone number to check
     * @return true if user exists, false otherwise
     */
    boolean existsByPhone(String phone);

    /**
     * Searches users by full name (case-insensitive, partial match)
     *
     * @param name the name or partial name to search for
     * @return list of matching users
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> searchByFullName(@Param("name") String name);

    /**
     * Searches users by email (case-insensitive, partial match)
     *
     * @param email the email or partial email to search for
     * @return list of matching users
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))")
    List<User> searchByEmail(@Param("email") String email);

    /**
     * Searches users by city
     *
     * @param city the city to search for
     * @return list of users in the specified city
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.address.city) = LOWER(:city)")
    List<User> findByCity(@Param("city") String city);

    /**
     * Finds top-rated users (rating above threshold)
     *
     * @param minRating the minimum rating threshold
     * @return list of users with rating above threshold
     */
    @Query("SELECT u FROM User u WHERE u.rating >= :minRating ORDER BY u.rating DESC")
    List<User> findTopRatedUsers(@Param("minRating") Double minRating);

    /**
     * Searches users by multiple criteria (name, email, or phone)
     *
     * @param searchTerm the search term to match against multiple fields
     * @return list of matching users
     */
    @Query("""
        SELECT u FROM User u
        WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        OR u.phone LIKE CONCAT('%', :searchTerm, '%')
        """)
    List<User> searchUsers(@Param("searchTerm") String searchTerm);
}

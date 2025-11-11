package com.uber.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * User Entity
 * Represents a user in the Uber platform (riders and drivers).
 *
 * Features:
 * - JPA Auditing for automatic timestamp management
 * - Validation constraints for data integrity
 * - Embedded address for flexible location storage
 * - Support for user ratings and ride statistics
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_email", columnList = "email", unique = true),
    @Index(name = "idx_user_phone", columnList = "phone", unique = true),
    @Index(name = "idx_user_created_at", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid E.164 format")
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    @Column(nullable = false, unique = true, length = 20)
    private String phone;

    @NotBlank(message = "Full name is required")
    @Size(max = 255, message = "Full name must not exceed 255 characters")
    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Size(max = 500, message = "Profile picture URL must not exceed 500 characters")
    @Column(name = "profile_picture", length = 500)
    private String profilePicture;

    @Past(message = "Date of birth must be in the past")
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Embedded
    @Valid
    private Address address;

    @Size(max = 10, message = "Preferred language code must not exceed 10 characters")
    @Column(name = "preferred_language", length = 10)
    @Builder.Default
    private String preferredLanguage = "en";

    @Size(max = 50, message = "Preferred payment method must not exceed 50 characters")
    @Column(name = "preferred_payment_method", length = 50)
    private String preferredPaymentMethod;

    @DecimalMin(value = "0.0", message = "Rating must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Rating must not exceed 5.0")
    @Column(precision = 3, scale = 2)
    @Builder.Default
    private Double rating = 0.0;

    @Min(value = 0, message = "Total rides must be at least 0")
    @Column(name = "total_rides")
    @Builder.Default
    private Integer totalRides = 0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Pre-persist hook to set default values
     */
    @PrePersist
    protected void onCreate() {
        if (rating == null) {
            rating = 0.0;
        }
        if (totalRides == null) {
            totalRides = 0;
        }
        if (preferredLanguage == null) {
            preferredLanguage = "en";
        }
    }

    /**
     * Increments the total rides count
     */
    public void incrementTotalRides() {
        this.totalRides = (this.totalRides == null ? 0 : this.totalRides) + 1;
    }

    /**
     * Updates user rating with a new rating value
     * Uses weighted average calculation
     *
     * @param newRating the new rating to incorporate
     */
    public void updateRating(Double newRating) {
        if (newRating == null || newRating < 0.0 || newRating > 5.0) {
            return;
        }

        if (this.rating == null || this.rating == 0.0) {
            this.rating = newRating;
        } else {
            int rides = this.totalRides == null ? 1 : this.totalRides;
            this.rating = ((this.rating * rides) + newRating) / (rides + 1);
        }
    }
}

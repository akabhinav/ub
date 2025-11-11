package com.uber.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.uber.user.model.Address;
import com.uber.user.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * User Profile DTO
 * Data Transfer Object for user profile information.
 *
 * This DTO is used for API responses to provide a clean representation
 * of user data without exposing internal entity structure.
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String email;
    private String phone;
    private String fullName;
    private String profilePicture;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;

    private Address address;
    private String preferredLanguage;
    private String preferredPaymentMethod;
    private Double rating;
    private Integer totalRides;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    /**
     * Creates a UserProfileDTO from a User entity
     *
     * @param user the user entity
     * @return the user profile DTO
     */
    public static UserProfileDTO fromEntity(User user) {
        if (user == null) {
            return null;
        }

        return UserProfileDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phone(user.getPhone())
                .fullName(user.getFullName())
                .profilePicture(user.getProfilePicture())
                .dateOfBirth(user.getDateOfBirth())
                .address(user.getAddress())
                .preferredLanguage(user.getPreferredLanguage())
                .preferredPaymentMethod(user.getPreferredPaymentMethod())
                .rating(user.getRating())
                .totalRides(user.getTotalRides())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /**
     * Creates a User entity from this DTO
     * Note: This should primarily be used for updates, not creation
     *
     * @return the user entity
     */
    public User toEntity() {
        return User.builder()
                .id(this.id)
                .email(this.email)
                .phone(this.phone)
                .fullName(this.fullName)
                .profilePicture(this.profilePicture)
                .dateOfBirth(this.dateOfBirth)
                .address(this.address)
                .preferredLanguage(this.preferredLanguage)
                .preferredPaymentMethod(this.preferredPaymentMethod)
                .rating(this.rating)
                .totalRides(this.totalRides)
                .createdAt(this.createdAt)
                .updatedAt(this.updatedAt)
                .build();
    }
}

package com.uber.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.uber.user.model.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Update Profile Request DTO
 * Data Transfer Object for user profile update requests.
 *
 * Includes validation constraints to ensure data integrity when
 * users update their profile information.
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid E.164 format")
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    private String phone;

    @Size(min = 2, max = 255, message = "Full name must be between 2 and 255 characters")
    private String fullName;

    @Size(max = 500, message = "Profile picture URL must not exceed 500 characters")
    private String profilePicture;

    @Past(message = "Date of birth must be in the past")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;

    @Valid
    private Address address;

    @Size(max = 10, message = "Preferred language code must not exceed 10 characters")
    private String preferredLanguage;

    @Size(max = 50, message = "Preferred payment method must not exceed 50 characters")
    private String preferredPaymentMethod;

    /**
     * Checks if the request has any non-null fields to update
     *
     * @return true if at least one field is set, false otherwise
     */
    public boolean hasUpdates() {
        return email != null ||
               phone != null ||
               fullName != null ||
               profilePicture != null ||
               dateOfBirth != null ||
               address != null ||
               preferredLanguage != null ||
               preferredPaymentMethod != null;
    }
}

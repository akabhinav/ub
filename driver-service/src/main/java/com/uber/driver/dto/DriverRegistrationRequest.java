package com.uber.driver.dto;

import com.uber.common.enums.VehicleType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverRegistrationRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "License number is required")
    @Size(max = 50, message = "License number must not exceed 50 characters")
    private String licenseNumber;

    @NotNull(message = "License expiry date is required")
    @Future(message = "License expiry date must be in the future")
    private LocalDate licenseExpiry;

    @Size(max = 50, message = "Vehicle ID must not exceed 50 characters")
    private String vehicleId;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @NotBlank(message = "Vehicle model is required")
    @Size(max = 100, message = "Vehicle model must not exceed 100 characters")
    private String vehicleModel;

    @NotBlank(message = "Vehicle plate is required")
    @Size(max = 20, message = "Vehicle plate must not exceed 20 characters")
    private String vehiclePlate;

    @NotNull(message = "Vehicle year is required")
    @Min(value = 1900, message = "Vehicle year must be after 1900")
    @Max(value = 2030, message = "Vehicle year must be before 2030")
    private Integer vehicleYear;

    @NotBlank(message = "Vehicle color is required")
    @Size(max = 30, message = "Vehicle color must not exceed 30 characters")
    private String vehicleColor;

    @Size(max = 1000, message = "Bank account info must not exceed 1000 characters")
    private String bankAccountInfo;

    private List<DocumentUploadRequest> documents;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DocumentUploadRequest {
        @NotBlank(message = "Document type is required")
        private String documentType;

        @NotBlank(message = "Document URL is required")
        private String documentUrl;
    }
}

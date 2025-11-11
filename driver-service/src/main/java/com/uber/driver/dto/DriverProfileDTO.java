package com.uber.driver.dto;

import com.uber.common.enums.DriverStatus;
import com.uber.common.enums.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverProfileDTO implements Serializable {

    private Long id;
    private Long userId;
    private String licenseNumber;
    private LocalDate licenseExpiry;
    private String vehicleId;
    private VehicleType vehicleType;
    private String vehicleModel;
    private String vehiclePlate;
    private Integer vehicleYear;
    private String vehicleColor;
    private DriverStatus status;
    private BigDecimal rating;
    private Long totalTrips;
    private Boolean isVerified;
    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime lastLocationUpdate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<DocumentDTO> documents;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DocumentDTO implements Serializable {
        private Long id;
        private String documentType;
        private String documentUrl;
        private Boolean verified;
        private LocalDateTime verifiedAt;
        private String rejectionReason;
    }
}

package com.uber.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverVerificationDTO {

    private Long driverId;
    private String name;
    private String email;
    private String phoneNumber;
    private String licenseNumber;
    private String licenseExpiry;
    private String vehicleRegistration;
    private String vehicleType;
    private String vehicleModel;
    private String vehicleYear;
    private String insuranceNumber;
    private String insuranceExpiry;
    private List<DocumentDTO> documents;
    private String verificationStatus;
    private LocalDateTime submittedAt;
    private String city;
    private String rejectionReason;
    private LocalDateTime verifiedAt;
    private String verifiedBy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DocumentDTO {
        private String type;
        private String url;
        private String status;
        private LocalDateTime uploadedAt;
    }
}

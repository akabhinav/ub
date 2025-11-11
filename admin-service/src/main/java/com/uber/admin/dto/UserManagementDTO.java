package com.uber.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserManagementDTO {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String status;
    private String city;
    private Integer totalTrips;
    private Double totalSpent;
    private Double averageRating;
    private LocalDateTime registeredAt;
    private LocalDateTime lastActiveAt;
    private Boolean verified;
    private String suspensionReason;
    private LocalDateTime suspendedAt;
}

package com.uber.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurgeInfo {

    private BigDecimal multiplier;

    private String demandLevel; // LOW, MEDIUM, HIGH, VERY_HIGH

    private String areaName;

    private String cityCode;

    private Integer activeDrivers;

    private Integer activeRides;

    private Double demandSupplyRatio;

    private LocalDateTime calculatedAt;

    private LocalDateTime expiresAt;

    private Boolean isSurgeActive;

    private String message;
}

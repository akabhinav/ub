package com.uber.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FareEstimateResponse {

    private String estimateId;

    private String vehicleType;

    private String cityCode;

    private PriceBreakdown priceBreakdown;

    private SurgeInfo surgeInfo;

    private String estimateRange; // e.g., "$15 - $20"

    private LocalDateTime estimatedAt;

    private LocalDateTime validUntil;

    private String promoCodeApplied;

    private Boolean surgeApplied;

    private String message;
}

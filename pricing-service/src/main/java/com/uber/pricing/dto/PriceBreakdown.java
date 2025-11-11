package com.uber.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceBreakdown {

    private BigDecimal basePrice;

    private BigDecimal distanceCharge;

    private BigDecimal timeCharge;

    private BigDecimal bookingFee;

    private BigDecimal surgeCharge;

    private BigDecimal subtotal;

    private BigDecimal discount;

    private BigDecimal totalFare;

    private BigDecimal minimumFare;

    private String currency = "USD";

    private Double distanceKm;

    private Integer durationMinutes;
}

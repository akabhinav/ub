package com.uber.trip.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripHistoryResponse {

    private List<TripResponse> trips;
    private Long totalTrips;
    private BigDecimal totalFare;
    private BigDecimal averageFare;
    private BigDecimal totalDistance;
}

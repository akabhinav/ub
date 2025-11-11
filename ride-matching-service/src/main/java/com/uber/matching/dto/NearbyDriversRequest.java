package com.uber.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NearbyDriversRequest {

    private Double latitude;

    private Double longitude;

    private Double radiusKm;

    private String vehicleType;

    private Integer limit;
}

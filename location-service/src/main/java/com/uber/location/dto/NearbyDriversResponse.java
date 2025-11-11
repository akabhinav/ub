package com.uber.location.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NearbyDriversResponse {

    private List<NearbyDriver> drivers;
    private int totalDrivers;
    private Double searchRadius; // in meters
    private LocationCoordinate searchCenter;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NearbyDriver {
        private String driverId;
        private Double latitude;
        private Double longitude;
        private Double distance; // in meters
        private Double speed;
        private Double heading;
        private LocalDateTime lastUpdate;
        private Boolean isOnline;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationCoordinate {
        private Double latitude;
        private Double longitude;
    }
}

package com.uber.location.dto;

import com.uber.location.model.UserType;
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
public class LocationHistoryResponse {

    private String userId;
    private UserType userType;
    private List<LocationPoint> locations;
    private int totalPoints;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationPoint {
        private String id;
        private Double latitude;
        private Double longitude;
        private Double speed;
        private Double heading;
        private Double accuracy;
        private LocalDateTime timestamp;
        private String rideId;
    }
}

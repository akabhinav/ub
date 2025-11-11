package com.uber.location.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "location_updates")
@CompoundIndex(name = "user_timestamp_idx", def = "{'userId': 1, 'timestamp': -1}")
@CompoundIndex(name = "ride_timestamp_idx", def = "{'rideId': 1, 'timestamp': -1}")
public class LocationUpdate {

    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed
    private UserType userType;

    private Double latitude;

    private Double longitude;

    // GeoJSON Point format for 2dsphere index (longitude, latitude)
    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint location;

    private Double speed; // in km/h

    private Double heading; // in degrees (0-360)

    private Double accuracy; // in meters

    @Indexed
    private LocalDateTime timestamp;

    @Indexed
    private String rideId; // Optional - only set when user is in an active ride

    private Boolean isOnline; // Driver availability status

    // TTL index - automatically delete records older than 7 days
    @Indexed(expireAfterSeconds = 604800) // 7 days
    private LocalDateTime expiresAt;

    // Inner class for GeoJSON Point
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeoJsonPoint {
        private String type = "Point";
        private double[] coordinates; // [longitude, latitude]

        public GeoJsonPoint(double longitude, double latitude) {
            this.type = "Point";
            this.coordinates = new double[]{longitude, latitude};
        }

        public double getLongitude() {
            return coordinates[0];
        }

        public double getLatitude() {
            return coordinates[1];
        }
    }
}

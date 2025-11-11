package com.uber.driver.repository;

import com.uber.common.enums.DriverStatus;
import com.uber.common.enums.VehicleType;
import com.uber.driver.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    Optional<Driver> findByUserId(Long userId);

    Optional<Driver> findByLicenseNumber(String licenseNumber);

    Optional<Driver> findByVehiclePlate(String vehiclePlate);

    List<Driver> findByStatus(DriverStatus status);

    List<Driver> findByStatusAndVehicleType(DriverStatus status, VehicleType vehicleType);

    /**
     * Find nearby drivers using PostGIS ST_DWithin function for efficient geospatial queries
     * This uses a spatial index and is optimized for 9 million+ drivers
     *
     * @param latitude Center point latitude
     * @param longitude Center point longitude
     * @param radiusMeters Search radius in meters
     * @param status Driver status filter
     * @param vehicleType Vehicle type filter
     * @return List of nearby drivers
     */
    @Query(value = """
        SELECT d.* FROM drivers d
        WHERE d.status = :status
        AND d.vehicle_type = :vehicleType
        AND d.is_verified = true
        AND d.current_location IS NOT NULL
        AND ST_DWithin(
            d.current_location::geography,
            ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
            :radiusMeters
        )
        ORDER BY ST_Distance(
            d.current_location::geography,
            ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
        ) ASC
        LIMIT :limit
        """, nativeQuery = true)
    List<Driver> findNearbyDrivers(
        @Param("latitude") Double latitude,
        @Param("longitude") Double longitude,
        @Param("radiusMeters") Double radiusMeters,
        @Param("status") String status,
        @Param("vehicleType") String vehicleType,
        @Param("limit") Integer limit
    );

    /**
     * Find nearby drivers for any vehicle type
     */
    @Query(value = """
        SELECT d.* FROM drivers d
        WHERE d.status = :status
        AND d.is_verified = true
        AND d.current_location IS NOT NULL
        AND ST_DWithin(
            d.current_location::geography,
            ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
            :radiusMeters
        )
        ORDER BY ST_Distance(
            d.current_location::geography,
            ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
        ) ASC
        LIMIT :limit
        """, nativeQuery = true)
    List<Driver> findNearbyDriversAnyType(
        @Param("latitude") Double latitude,
        @Param("longitude") Double longitude,
        @Param("radiusMeters") Double radiusMeters,
        @Param("status") String status,
        @Param("limit") Integer limit
    );

    /**
     * Update driver location efficiently without loading entire entity
     */
    @Modifying
    @Query(value = """
        UPDATE drivers
        SET current_latitude = :latitude,
            current_longitude = :longitude,
            current_location = ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326),
            last_location_update = :updateTime,
            updated_at = :updateTime
        WHERE id = :driverId
        """, nativeQuery = true)
    int updateDriverLocation(
        @Param("driverId") Long driverId,
        @Param("latitude") Double latitude,
        @Param("longitude") Double longitude,
        @Param("updateTime") LocalDateTime updateTime
    );

    /**
     * Update driver status efficiently
     */
    @Modifying
    @Query("UPDATE Driver d SET d.status = :status, d.updatedAt = :updateTime WHERE d.id = :driverId")
    int updateDriverStatus(
        @Param("driverId") Long driverId,
        @Param("status") DriverStatus status,
        @Param("updateTime") LocalDateTime updateTime
    );

    /**
     * Find all available drivers (cached)
     */
    @Query("SELECT d FROM Driver d WHERE d.status = :status AND d.isVerified = true")
    List<Driver> findAvailableDrivers(@Param("status") DriverStatus status);

    /**
     * Count drivers by status
     */
    Long countByStatus(DriverStatus status);

    /**
     * Count drivers by status and vehicle type
     */
    Long countByStatusAndVehicleType(DriverStatus status, VehicleType vehicleType);

    /**
     * Find drivers with expired licenses
     */
    @Query("SELECT d FROM Driver d WHERE d.licenseExpiry < :currentDate")
    List<Driver> findDriversWithExpiredLicense(@Param("currentDate") java.time.LocalDate currentDate);

    /**
     * Find drivers that haven't updated location recently (for cleanup/monitoring)
     */
    @Query("SELECT d FROM Driver d WHERE d.status = :status AND d.lastLocationUpdate < :cutoffTime")
    List<Driver> findDriversWithStaleLocation(
        @Param("status") DriverStatus status,
        @Param("cutoffTime") LocalDateTime cutoffTime
    );
}

package com.uber.pricing.repository;

import com.uber.pricing.entity.SurgePricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SurgePricingRepository extends JpaRepository<SurgePricing, Long> {

    @Query(value = "SELECT sp.* FROM surge_pricing sp " +
                   "WHERE sp.active = true " +
                   "AND sp.expires_at > :currentTime " +
                   "AND ST_Contains(sp.area, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)) " +
                   "ORDER BY sp.calculated_at DESC " +
                   "LIMIT 1",
           nativeQuery = true)
    Optional<SurgePricing> findByLocationAndActive(
        @Param("latitude") double latitude,
        @Param("longitude") double longitude,
        @Param("currentTime") LocalDateTime currentTime
    );

    List<SurgePricing> findByCityCodeAndActiveTrue(String cityCode);

    @Query("SELECT sp FROM SurgePricing sp WHERE sp.expiresAt < :currentTime AND sp.active = true")
    List<SurgePricing> findExpiredSurge(@Param("currentTime") LocalDateTime currentTime);

    @Query("SELECT sp FROM SurgePricing sp WHERE sp.cityCode = :cityCode " +
           "AND sp.active = true " +
           "AND sp.expiresAt > :currentTime " +
           "ORDER BY sp.currentMultiplier DESC")
    List<SurgePricing> findActiveSurgeByCity(
        @Param("cityCode") String cityCode,
        @Param("currentTime") LocalDateTime currentTime
    );

    @Query("SELECT sp FROM SurgePricing sp WHERE sp.areaName = :areaName " +
           "AND sp.cityCode = :cityCode " +
           "AND sp.active = true " +
           "AND sp.expiresAt > :currentTime")
    Optional<SurgePricing> findByAreaNameAndCity(
        @Param("areaName") String areaName,
        @Param("cityCode") String cityCode,
        @Param("currentTime") LocalDateTime currentTime
    );
}

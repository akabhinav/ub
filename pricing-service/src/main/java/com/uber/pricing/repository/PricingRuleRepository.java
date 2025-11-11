package com.uber.pricing.repository;

import com.uber.pricing.entity.PricingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

    @Query("SELECT pr FROM PricingRule pr WHERE pr.vehicleType = :vehicleType " +
           "AND pr.cityCode = :cityCode " +
           "AND pr.active = true " +
           "AND :currentTime BETWEEN pr.validFrom AND pr.validTo " +
           "ORDER BY pr.createdAt DESC")
    Optional<PricingRule> findActiveRuleByVehicleTypeAndCity(
        @Param("vehicleType") String vehicleType,
        @Param("cityCode") String cityCode,
        @Param("currentTime") LocalDateTime currentTime
    );

    List<PricingRule> findByVehicleTypeAndCityCodeAndActiveTrue(String vehicleType, String cityCode);

    List<PricingRule> findByCityCodeAndActiveTrue(String cityCode);

    @Query("SELECT DISTINCT pr.vehicleType FROM PricingRule pr WHERE pr.cityCode = :cityCode AND pr.active = true")
    List<String> findDistinctVehicleTypesByCity(@Param("cityCode") String cityCode);

    @Query("SELECT pr FROM PricingRule pr WHERE pr.validTo < :currentTime AND pr.active = true")
    List<PricingRule> findExpiredRules(@Param("currentTime") LocalDateTime currentTime);
}

package com.uber.pricing.service;

import com.uber.pricing.dto.*;
import com.uber.pricing.entity.PricingRule;
import com.uber.pricing.entity.SurgePricing;
import com.uber.pricing.repository.PricingRuleRepository;
import com.uber.pricing.repository.SurgePricingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PricingService {

    private final PricingRuleRepository pricingRuleRepository;
    private final SurgePricingRepository surgePricingRepository;
    private final SurgeCalculator surgeCalculator;

    /**
     * Calculate fare based on distance, duration, vehicle type, and pickup location
     */
    @Transactional(readOnly = true)
    public FareEstimateResponse calculateFare(
            Double distance,
            Integer duration,
            String vehicleType,
            Double pickupLat,
            Double pickupLon,
            String cityCode,
            String promoCode
    ) {
        log.info("Calculating fare: distance={} km, duration={} min, vehicleType={}, city={}",
                 distance, duration, vehicleType, cityCode);

        // Get pricing rule
        PricingRule pricingRule = getPricingRule(vehicleType, cityCode);

        // Calculate base fare
        BigDecimal baseFare = calculateBaseFare(distance, duration, pricingRule);

        // Get surge multiplier
        SurgeInfo surgeInfo = getSurgeMultiplier(pickupLat, pickupLon);

        // Apply surge
        BigDecimal surgeCharge = BigDecimal.ZERO;
        BigDecimal totalBeforeDiscount = baseFare.add(pricingRule.getBookingFee());

        if (surgeInfo.getIsSurgeActive() && surgeInfo.getMultiplier().compareTo(BigDecimal.ONE) > 0) {
            BigDecimal surgeMultiplier = surgeInfo.getMultiplier().subtract(BigDecimal.ONE);
            surgeCharge = baseFare.multiply(surgeMultiplier).setScale(2, RoundingMode.HALF_UP);
            totalBeforeDiscount = totalBeforeDiscount.add(surgeCharge);
        }

        // Apply minimum fare
        if (totalBeforeDiscount.compareTo(pricingRule.getMinimumFare()) < 0) {
            totalBeforeDiscount = pricingRule.getMinimumFare();
        }

        // Apply promo code
        BigDecimal discount = applyPromoCode(promoCode, totalBeforeDiscount);
        BigDecimal totalFare = totalBeforeDiscount.subtract(discount);

        // Build price breakdown
        PriceBreakdown breakdown = PriceBreakdown.builder()
                .basePrice(pricingRule.getBasePrice())
                .distanceCharge(pricingRule.getPricePerKm().multiply(BigDecimal.valueOf(distance))
                        .setScale(2, RoundingMode.HALF_UP))
                .timeCharge(pricingRule.getPricePerMinute().multiply(BigDecimal.valueOf(duration))
                        .setScale(2, RoundingMode.HALF_UP))
                .bookingFee(pricingRule.getBookingFee())
                .surgeCharge(surgeCharge)
                .subtotal(totalBeforeDiscount)
                .discount(discount)
                .totalFare(totalFare)
                .minimumFare(pricingRule.getMinimumFare())
                .distanceKm(distance)
                .durationMinutes(duration)
                .build();

        // Build response
        LocalDateTime now = LocalDateTime.now();
        return FareEstimateResponse.builder()
                .estimateId(UUID.randomUUID().toString())
                .vehicleType(vehicleType)
                .cityCode(cityCode)
                .priceBreakdown(breakdown)
                .surgeInfo(surgeInfo)
                .estimatedAt(now)
                .validUntil(now.plusMinutes(5))
                .promoCodeApplied(promoCode)
                .surgeApplied(surgeInfo.getIsSurgeActive())
                .message("Fare estimate calculated successfully")
                .build();
    }

    /**
     * Get fare estimate from request
     */
    public FareEstimateResponse getEstimate(FareEstimateRequest request) {
        return calculateFare(
                request.getDistanceKm(),
                request.getDurationMinutes(),
                request.getVehicleType(),
                request.getPickupLatitude(),
                request.getPickupLongitude(),
                request.getCityCode(),
                request.getPromoCode()
        );
    }

    /**
     * Get surge multiplier for a location
     */
    @Cacheable(value = "surge", key = "#lat + '_' + #lon")
    public SurgeInfo getSurgeMultiplier(Double lat, Double lon) {
        log.debug("Getting surge multiplier for location: lat={}, lon={}", lat, lon);

        Optional<SurgePricing> surgePricingOpt = surgePricingRepository
                .findByLocationAndActive(lat, lon, LocalDateTime.now());

        if (surgePricingOpt.isPresent()) {
            SurgePricing surgePricing = surgePricingOpt.get();
            return buildSurgeInfo(surgePricing, true);
        }

        // No surge active for this location
        return SurgeInfo.builder()
                .multiplier(BigDecimal.ONE)
                .demandLevel("LOW")
                .isSurgeActive(false)
                .calculatedAt(LocalDateTime.now())
                .message("No surge pricing in effect")
                .build();
    }

    /**
     * Update surge pricing based on demand/supply ratio
     */
    @Transactional
    @CacheEvict(value = "surge", allEntries = true)
    public SurgePricing updateSurgePricing(
            String areaName,
            String cityCode,
            int activeRides,
            int activeDrivers,
            org.locationtech.jts.geom.Polygon area
    ) {
        log.info("Updating surge pricing: area={}, city={}, rides={}, drivers={}",
                 areaName, cityCode, activeRides, activeDrivers);

        // Calculate surge using SurgeCalculator
        SurgeCalculator.SurgeResult surgeResult = surgeCalculator.calculateSurge(activeRides, activeDrivers);

        // Find existing surge pricing for this area or create new
        Optional<SurgePricing> existingOpt = surgePricingRepository
                .findByAreaNameAndCity(areaName, cityCode, LocalDateTime.now());

        SurgePricing surgePricing;
        if (existingOpt.isPresent()) {
            surgePricing = existingOpt.get();
            surgePricing.setCurrentMultiplier(surgeResult.getMultiplier());
            surgePricing.setDemandLevel(surgeResult.getDemandLevel());
            surgePricing.setActiveDrivers(activeDrivers);
            surgePricing.setActiveRides(activeRides);
            surgePricing.setCalculatedAt(LocalDateTime.now());
            surgePricing.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        } else {
            surgePricing = new SurgePricing();
            surgePricing.setArea(area);
            surgePricing.setAreaName(areaName);
            surgePricing.setCityCode(cityCode);
            surgePricing.setCurrentMultiplier(surgeResult.getMultiplier());
            surgePricing.setDemandLevel(surgeResult.getDemandLevel());
            surgePricing.setActiveDrivers(activeDrivers);
            surgePricing.setActiveRides(activeRides);
            surgePricing.setCalculatedAt(LocalDateTime.now());
            surgePricing.setExpiresAt(LocalDateTime.now().plusMinutes(5));
            surgePricing.setActive(true);
        }

        return surgePricingRepository.save(surgePricing);
    }

    /**
     * Apply promo code and calculate discount
     */
    public BigDecimal applyPromoCode(String promoCode, BigDecimal amount) {
        if (promoCode == null || promoCode.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // TODO: Integrate with promotion service
        // For now, apply simple logic
        log.info("Applying promo code: {}", promoCode);

        return switch (promoCode.toUpperCase()) {
            case "FIRST10" -> amount.multiply(BigDecimal.valueOf(0.10)).setScale(2, RoundingMode.HALF_UP);
            case "SAVE20" -> amount.multiply(BigDecimal.valueOf(0.20)).setScale(2, RoundingMode.HALF_UP);
            case "FLAT50" -> BigDecimal.valueOf(50).min(amount);
            default -> BigDecimal.ZERO;
        };
    }

    /**
     * Get pricing rule for vehicle type and city
     */
    @Cacheable(value = "pricingRules", key = "#vehicleType + '_' + #cityCode")
    private PricingRule getPricingRule(String vehicleType, String cityCode) {
        return pricingRuleRepository
                .findActiveRuleByVehicleTypeAndCity(vehicleType, cityCode, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException(
                        "No active pricing rule found for vehicle type: " + vehicleType + " in city: " + cityCode
                ));
    }

    /**
     * Calculate base fare without surge
     */
    private BigDecimal calculateBaseFare(Double distance, Integer duration, PricingRule rule) {
        BigDecimal distanceCharge = rule.getPricePerKm()
                .multiply(BigDecimal.valueOf(distance))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal timeCharge = rule.getPricePerMinute()
                .multiply(BigDecimal.valueOf(duration))
                .setScale(2, RoundingMode.HALF_UP);

        return rule.getBasePrice().add(distanceCharge).add(timeCharge);
    }

    /**
     * Build SurgeInfo DTO from SurgePricing entity
     */
    private SurgeInfo buildSurgeInfo(SurgePricing surgePricing, boolean isActive) {
        String message = surgeCalculator.getDemandLevelMessage(
                surgePricing.getDemandLevel(),
                surgePricing.getCurrentMultiplier()
        );

        double ratio = surgePricing.getActiveDrivers() > 0
                ? (double) surgePricing.getActiveRides() / surgePricing.getActiveDrivers()
                : 0.0;

        return SurgeInfo.builder()
                .multiplier(surgePricing.getCurrentMultiplier())
                .demandLevel(surgePricing.getDemandLevel())
                .areaName(surgePricing.getAreaName())
                .cityCode(surgePricing.getCityCode())
                .activeDrivers(surgePricing.getActiveDrivers())
                .activeRides(surgePricing.getActiveRides())
                .demandSupplyRatio(ratio)
                .calculatedAt(surgePricing.getCalculatedAt())
                .expiresAt(surgePricing.getExpiresAt())
                .isSurgeActive(isActive)
                .message(message)
                .build();
    }

    /**
     * Scheduled task to clean up expired surge pricing
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    @Transactional
    @CacheEvict(value = "surge", allEntries = true)
    public void cleanupExpiredSurge() {
        log.info("Cleaning up expired surge pricing data");
        var expiredSurges = surgePricingRepository.findExpiredSurge(LocalDateTime.now());
        expiredSurges.forEach(surge -> {
            surge.setActive(false);
            surgePricingRepository.save(surge);
        });
        log.info("Deactivated {} expired surge entries", expiredSurges.size());
    }
}

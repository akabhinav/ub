package com.uber.pricing.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@Slf4j
public class SurgeCalculator {

    // Surge thresholds
    private static final double BALANCED_THRESHOLD = 1.0;
    private static final double MEDIUM_DEMAND_THRESHOLD = 1.3;
    private static final double HIGH_DEMAND_THRESHOLD = 1.8;
    private static final double VERY_HIGH_DEMAND_THRESHOLD = 2.5;

    // Surge multipliers
    private static final BigDecimal NO_SURGE = BigDecimal.valueOf(1.0);
    private static final BigDecimal LOW_SURGE = BigDecimal.valueOf(1.2);
    private static final BigDecimal MEDIUM_SURGE = BigDecimal.valueOf(1.5);
    private static final BigDecimal HIGH_SURGE = BigDecimal.valueOf(2.0);
    private static final BigDecimal VERY_HIGH_SURGE = BigDecimal.valueOf(2.5);
    private static final BigDecimal EXTREME_SURGE = BigDecimal.valueOf(3.0);

    /**
     * Calculate surge multiplier based on demand/supply ratio
     * Formula: demandSupplyRatio = activeRides / activeDrivers
     *
     * @param activeRides Number of active rides in the area
     * @param activeDrivers Number of active drivers in the area
     * @return Surge multiplier and demand level
     */
    public SurgeResult calculateSurge(int activeRides, int activeDrivers) {
        log.debug("Calculating surge: activeRides={}, activeDrivers={}", activeRides, activeDrivers);

        // Handle edge cases
        if (activeDrivers == 0) {
            log.warn("No active drivers available, applying extreme surge");
            return new SurgeResult(EXTREME_SURGE, "VERY_HIGH", Double.MAX_VALUE);
        }

        if (activeRides == 0) {
            log.debug("No active rides, no surge applied");
            return new SurgeResult(NO_SURGE, "LOW", 0.0);
        }

        // Calculate demand/supply ratio
        double demandSupplyRatio = (double) activeRides / activeDrivers;

        // Determine surge multiplier and demand level based on ratio
        BigDecimal surgeMultiplier;
        String demandLevel;

        if (demandSupplyRatio < BALANCED_THRESHOLD) {
            // Supply exceeds demand - no surge
            surgeMultiplier = NO_SURGE;
            demandLevel = "LOW";
        } else if (demandSupplyRatio < MEDIUM_DEMAND_THRESHOLD) {
            // Slightly higher demand - low surge
            surgeMultiplier = LOW_SURGE;
            demandLevel = "MEDIUM";
        } else if (demandSupplyRatio < HIGH_DEMAND_THRESHOLD) {
            // Moderate demand - medium surge
            surgeMultiplier = MEDIUM_SURGE;
            demandLevel = "HIGH";
        } else if (demandSupplyRatio < VERY_HIGH_DEMAND_THRESHOLD) {
            // High demand - high surge
            surgeMultiplier = HIGH_SURGE;
            demandLevel = "VERY_HIGH";
        } else {
            // Very high demand - extreme surge
            // Calculate dynamic surge for extreme cases
            surgeMultiplier = calculateDynamicSurge(demandSupplyRatio);
            demandLevel = "VERY_HIGH";
        }

        log.info("Surge calculated: ratio={}, multiplier={}, level={}",
                 String.format("%.2f", demandSupplyRatio), surgeMultiplier, demandLevel);

        return new SurgeResult(surgeMultiplier, demandLevel, demandSupplyRatio);
    }

    /**
     * Calculate dynamic surge for extreme demand scenarios
     */
    private BigDecimal calculateDynamicSurge(double demandSupplyRatio) {
        // For ratios > 2.5, scale surge logarithmically
        // Cap at 5.0x to avoid extreme prices
        double dynamicMultiplier = Math.min(1.0 + (Math.log(demandSupplyRatio) * 0.8), 5.0);
        return BigDecimal.valueOf(dynamicMultiplier).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Get demand level description for UI
     */
    public String getDemandLevelMessage(String demandLevel, BigDecimal multiplier) {
        return switch (demandLevel) {
            case "LOW" -> "Prices are normal";
            case "MEDIUM" -> String.format("Prices are slightly higher due to increased demand (%.1fx)", multiplier);
            case "HIGH" -> String.format("Prices are higher due to high demand (%.1fx)", multiplier);
            case "VERY_HIGH" -> String.format("Prices are significantly higher due to very high demand (%.1fx)", multiplier);
            default -> "Demand information unavailable";
        };
    }

    /**
     * Result object containing surge calculation details
     */
    public static class SurgeResult {
        private final BigDecimal multiplier;
        private final String demandLevel;
        private final double demandSupplyRatio;

        public SurgeResult(BigDecimal multiplier, String demandLevel, double demandSupplyRatio) {
            this.multiplier = multiplier;
            this.demandLevel = demandLevel;
            this.demandSupplyRatio = demandSupplyRatio;
        }

        public BigDecimal getMultiplier() {
            return multiplier;
        }

        public String getDemandLevel() {
            return demandLevel;
        }

        public double getDemandSupplyRatio() {
            return demandSupplyRatio;
        }
    }
}

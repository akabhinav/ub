package com.uber.pricing.config;

import java.math.BigDecimal;

/**
 * Constants used throughout the Pricing Service
 */
public final class PricingConstants {

    private PricingConstants() {
        // Prevent instantiation
    }

    // Vehicle Types
    public static final String VEHICLE_TYPE_SEDAN = "SEDAN";
    public static final String VEHICLE_TYPE_SUV = "SUV";
    public static final String VEHICLE_TYPE_PREMIUM = "PREMIUM";
    public static final String VEHICLE_TYPE_BIKE = "BIKE";

    // Demand Levels
    public static final String DEMAND_LOW = "LOW";
    public static final String DEMAND_MEDIUM = "MEDIUM";
    public static final String DEMAND_HIGH = "HIGH";
    public static final String DEMAND_VERY_HIGH = "VERY_HIGH";

    // Surge Multipliers
    public static final BigDecimal SURGE_NONE = BigDecimal.valueOf(1.0);
    public static final BigDecimal SURGE_LOW = BigDecimal.valueOf(1.2);
    public static final BigDecimal SURGE_MEDIUM = BigDecimal.valueOf(1.5);
    public static final BigDecimal SURGE_HIGH = BigDecimal.valueOf(2.0);
    public static final BigDecimal SURGE_VERY_HIGH = BigDecimal.valueOf(2.5);
    public static final BigDecimal SURGE_MAX = BigDecimal.valueOf(5.0);

    // Surge Thresholds (Demand/Supply Ratios)
    public static final double THRESHOLD_BALANCED = 1.0;
    public static final double THRESHOLD_MEDIUM = 1.3;
    public static final double THRESHOLD_HIGH = 1.8;
    public static final double THRESHOLD_VERY_HIGH = 2.5;

    // Cache Names
    public static final String CACHE_PRICING_RULES = "pricingRules";
    public static final String CACHE_SURGE = "surge";

    // Cache TTL (in seconds)
    public static final long CACHE_TTL_PRICING_RULES = 3600; // 1 hour
    public static final long CACHE_TTL_SURGE = 300; // 5 minutes

    // Time Settings
    public static final int SURGE_EXPIRATION_MINUTES = 5;
    public static final int ESTIMATE_VALIDITY_MINUTES = 5;
    public static final int SURGE_UPDATE_INTERVAL_MS = 60000; // 1 minute

    // Currency
    public static final String DEFAULT_CURRENCY = "USD";

    // Precision
    public static final int DECIMAL_SCALE = 2;

    // Promo Codes
    public static final String PROMO_FIRST10 = "FIRST10";
    public static final String PROMO_SAVE20 = "SAVE20";
    public static final String PROMO_FLAT50 = "FLAT50";

    // City Codes
    public static final String CITY_SF = "SF";
    public static final String CITY_NY = "NY";
    public static final String CITY_LA = "LA";
    public static final String CITY_CHI = "CHI";
    public static final String CITY_BOS = "BOS";

    // Error Messages
    public static final String ERROR_NO_PRICING_RULE = "No active pricing rule found for vehicle type: %s in city: %s";
    public static final String ERROR_NO_SURGE_DATA = "No surge data available for the specified location";
    public static final String ERROR_INVALID_COORDINATES = "Invalid coordinates provided";
    public static final String ERROR_INVALID_DISTANCE = "Distance must be positive";
    public static final String ERROR_INVALID_DURATION = "Duration must be positive";

    // Success Messages
    public static final String SUCCESS_FARE_CALCULATED = "Fare calculated successfully";
    public static final String SUCCESS_SURGE_UPDATED = "Surge pricing updated successfully";
    public static final String SUCCESS_PRICING_RULE_CREATED = "Pricing rule created successfully";

    // API Paths
    public static final String API_BASE = "/api/pricing";
    public static final String API_ESTIMATE = "/estimate";
    public static final String API_CALCULATE = "/calculate";
    public static final String API_SURGE = "/surge";
    public static final String API_RULES = "/rules";
    public static final String API_VEHICLE_TYPES = "/vehicle-types";
    public static final String API_HEALTH = "/health";

    // SRID for PostGIS (WGS84)
    public static final int SRID_WGS84 = 4326;
}

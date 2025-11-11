package com.uber.pricing.controller;

import com.uber.pricing.dto.FareEstimateRequest;
import com.uber.pricing.dto.FareEstimateResponse;
import com.uber.pricing.dto.SurgeInfo;
import com.uber.pricing.entity.PricingRule;
import com.uber.pricing.repository.PricingRuleRepository;
import com.uber.pricing.service.PricingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
@Slf4j
public class PricingController {

    private final PricingService pricingService;
    private final PricingRuleRepository pricingRuleRepository;

    /**
     * POST /api/pricing/estimate - Get fare estimate
     */
    @PostMapping("/estimate")
    public ResponseEntity<FareEstimateResponse> getEstimate(
            @Valid @RequestBody FareEstimateRequest request) {
        log.info("Received fare estimate request for vehicle type: {}, city: {}",
                 request.getVehicleType(), request.getCityCode());

        FareEstimateResponse response = pricingService.getEstimate(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/pricing/surge - Get surge pricing info for a location
     */
    @GetMapping("/surge")
    public ResponseEntity<SurgeInfo> getSurgeInfo(
            @RequestParam Double latitude,
            @RequestParam Double longitude) {
        log.info("Getting surge info for location: lat={}, lon={}", latitude, longitude);

        SurgeInfo surgeInfo = pricingService.getSurgeMultiplier(latitude, longitude);
        return ResponseEntity.ok(surgeInfo);
    }

    /**
     * POST /api/pricing/calculate - Calculate fare with explicit parameters
     */
    @PostMapping("/calculate")
    public ResponseEntity<FareEstimateResponse> calculateFare(
            @RequestParam Double distance,
            @RequestParam Integer duration,
            @RequestParam String vehicleType,
            @RequestParam Double pickupLat,
            @RequestParam Double pickupLon,
            @RequestParam String cityCode,
            @RequestParam(required = false) String promoCode) {
        log.info("Calculating fare: distance={}, duration={}, vehicleType={}, city={}",
                 distance, duration, vehicleType, cityCode);

        FareEstimateResponse response = pricingService.calculateFare(
                distance, duration, vehicleType, pickupLat, pickupLon, cityCode, promoCode
        );
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/pricing/rules - Get all active pricing rules
     */
    @GetMapping("/rules")
    public ResponseEntity<List<PricingRule>> getPricingRules(
            @RequestParam(required = false) String cityCode,
            @RequestParam(required = false) String vehicleType) {
        log.info("Getting pricing rules: city={}, vehicleType={}", cityCode, vehicleType);

        List<PricingRule> rules;

        if (cityCode != null && vehicleType != null) {
            rules = pricingRuleRepository.findByVehicleTypeAndCityCodeAndActiveTrue(vehicleType, cityCode);
        } else if (cityCode != null) {
            rules = pricingRuleRepository.findByCityCodeAndActiveTrue(cityCode);
        } else {
            rules = pricingRuleRepository.findAll().stream()
                    .filter(PricingRule::getActive)
                    .toList();
        }

        return ResponseEntity.ok(rules);
    }

    /**
     * GET /api/pricing/rules/{id} - Get specific pricing rule
     */
    @GetMapping("/rules/{id}")
    public ResponseEntity<PricingRule> getPricingRule(@PathVariable Long id) {
        log.info("Getting pricing rule: id={}", id);

        return pricingRuleRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/pricing/rules - Create new pricing rule
     */
    @PostMapping("/rules")
    public ResponseEntity<PricingRule> createPricingRule(@Valid @RequestBody PricingRule pricingRule) {
        log.info("Creating pricing rule for vehicle type: {}, city: {}",
                 pricingRule.getVehicleType(), pricingRule.getCityCode());

        PricingRule saved = pricingRuleRepository.save(pricingRule);
        return ResponseEntity.ok(saved);
    }

    /**
     * PUT /api/pricing/rules/{id} - Update pricing rule
     */
    @PutMapping("/rules/{id}")
    public ResponseEntity<PricingRule> updatePricingRule(
            @PathVariable Long id,
            @Valid @RequestBody PricingRule pricingRule) {
        log.info("Updating pricing rule: id={}", id);

        return pricingRuleRepository.findById(id)
                .map(existing -> {
                    pricingRule.setId(id);
                    PricingRule updated = pricingRuleRepository.save(pricingRule);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/pricing/rules/{id} - Deactivate pricing rule
     */
    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> deletePricingRule(@PathVariable Long id) {
        log.info("Deactivating pricing rule: id={}", id);

        return pricingRuleRepository.findById(id)
                .map(rule -> {
                    rule.setActive(false);
                    pricingRuleRepository.save(rule);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/pricing/vehicle-types - Get available vehicle types for a city
     */
    @GetMapping("/vehicle-types")
    public ResponseEntity<Map<String, Object>> getVehicleTypes(@RequestParam String cityCode) {
        log.info("Getting vehicle types for city: {}", cityCode);

        List<String> vehicleTypes = pricingRuleRepository.findDistinctVehicleTypesByCity(cityCode);

        Map<String, Object> response = new HashMap<>();
        response.put("cityCode", cityCode);
        response.put("vehicleTypes", vehicleTypes);
        response.put("count", vehicleTypes.size());

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/pricing/health - Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "pricing-service");
        health.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(health);
    }
}

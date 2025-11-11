package com.uber.pricing.controller;

import com.uber.pricing.dto.SurgeUpdateRequest;
import com.uber.pricing.entity.SurgePricing;
import com.uber.pricing.repository.SurgePricingRepository;
import com.uber.pricing.service.SurgeUpdateService;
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
@RequestMapping("/api/pricing/admin/surge")
@RequiredArgsConstructor
@Slf4j
public class SurgeAdminController {

    private final SurgeUpdateService surgeUpdateService;
    private final SurgePricingRepository surgePricingRepository;

    /**
     * POST /api/pricing/admin/surge/update - Manually update surge pricing
     */
    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> updateSurge(
            @Valid @RequestBody SurgeUpdateRequest request) {
        log.info("Manual surge update request: area={}, city={}",
                 request.getAreaName(), request.getCityCode());

        surgeUpdateService.triggerSurgeUpdate(
                request.getAreaName(),
                request.getCityCode(),
                request.getActiveRides(),
                request.getActiveDrivers()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Surge pricing updated successfully");
        response.put("area", request.getAreaName());
        response.put("city", request.getCityCode());
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/pricing/admin/surge/create - Create new surge area
     */
    @PostMapping("/create")
    public ResponseEntity<SurgePricing> createSurgeArea(
            @Valid @RequestBody SurgeUpdateRequest request) {
        log.info("Creating new surge area: {} in {}", request.getAreaName(), request.getCityCode());

        if (request.getCoordinates() == null || request.getCoordinates().length != 4) {
            throw new IllegalArgumentException("Coordinates must contain 4 values: [minLon, minLat, maxLon, maxLat]");
        }

        SurgePricing created = surgeUpdateService.createSurgeArea(
                request.getAreaName(),
                request.getCityCode(),
                request.getCoordinates()
        );

        return ResponseEntity.ok(created);
    }

    /**
     * GET /api/pricing/admin/surge/all - Get all surge pricing data
     */
    @GetMapping("/all")
    public ResponseEntity<List<SurgePricing>> getAllSurge(
            @RequestParam(required = false) String cityCode,
            @RequestParam(required = false) Boolean activeOnly) {
        log.info("Getting all surge data: city={}, activeOnly={}", cityCode, activeOnly);

        List<SurgePricing> surges;

        if (cityCode != null && Boolean.TRUE.equals(activeOnly)) {
            surges = surgePricingRepository.findActiveSurgeByCity(cityCode, LocalDateTime.now());
        } else if (cityCode != null) {
            surges = surgePricingRepository.findByCityCodeAndActiveTrue(cityCode);
        } else {
            surges = surgePricingRepository.findAll();
        }

        return ResponseEntity.ok(surges);
    }

    /**
     * GET /api/pricing/admin/surge/{id} - Get specific surge pricing
     */
    @GetMapping("/{id}")
    public ResponseEntity<SurgePricing> getSurge(@PathVariable Long id) {
        log.info("Getting surge data: id={}", id);

        return surgePricingRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/pricing/admin/surge/{id} - Deactivate surge pricing
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deactivateSurge(@PathVariable Long id) {
        log.info("Deactivating surge: id={}", id);

        return surgePricingRepository.findById(id)
                .map(surge -> {
                    surge.setActive(false);
                    surgePricingRepository.save(surge);

                    Map<String, Object> response = new HashMap<>();
                    response.put("status", "success");
                    response.put("message", "Surge pricing deactivated");
                    response.put("id", id);

                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/pricing/admin/surge/trigger-update - Trigger surge update for all areas
     */
    @PostMapping("/trigger-update")
    public ResponseEntity<Map<String, Object>> triggerSurgeUpdateAll() {
        log.info("Triggering surge update for all areas");

        surgeUpdateService.updateAllSurgePricing();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Surge update triggered for all areas");
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/pricing/admin/surge/stats - Get surge statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSurgeStats(
            @RequestParam(required = false) String cityCode) {
        log.info("Getting surge statistics for city: {}", cityCode);

        List<SurgePricing> surges = cityCode != null
                ? surgePricingRepository.findActiveSurgeByCity(cityCode, LocalDateTime.now())
                : surgePricingRepository.findAll();

        long activeCount = surges.stream().filter(SurgePricing::getActive).count();
        long highDemandCount = surges.stream()
                .filter(s -> "HIGH".equals(s.getDemandLevel()) || "VERY_HIGH".equals(s.getDemandLevel()))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAreas", surges.size());
        stats.put("activeAreas", activeCount);
        stats.put("highDemandAreas", highDemandCount);
        stats.put("cityCode", cityCode);
        stats.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(stats);
    }
}

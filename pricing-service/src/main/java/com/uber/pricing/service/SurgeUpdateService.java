package com.uber.pricing.service;

import com.uber.pricing.entity.SurgePricing;
import com.uber.pricing.repository.SurgePricingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Polygon;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * Service for scheduled surge pricing updates
 * This would typically integrate with the Driver and Ride services to get real-time data
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SurgeUpdateService {

    private final PricingService pricingService;
    private final SurgePricingRepository surgePricingRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory();
    private final Random random = new Random();

    /**
     * Scheduled task to update surge pricing for all areas
     * In production, this would fetch real-time data from Driver and Ride services
     */
    @Scheduled(fixedRate = 60000) // Every minute
    @Transactional
    public void updateAllSurgePricing() {
        log.info("Starting scheduled surge pricing update");

        try {
            // Get all active surge areas
            List<SurgePricing> activeSurges = surgePricingRepository.findAll().stream()
                    .filter(SurgePricing::getActive)
                    .toList();

            log.info("Updating {} active surge areas", activeSurges.size());

            for (SurgePricing surge : activeSurges) {
                updateSurgeForArea(surge);
            }

            log.info("Completed scheduled surge pricing update");
        } catch (Exception e) {
            log.error("Error updating surge pricing", e);
        }
    }

    /**
     * Update surge pricing for a specific area
     * In production, this would call Driver and Ride services via REST/gRPC
     */
    private void updateSurgeForArea(SurgePricing surge) {
        // TODO: Replace with actual service calls
        // Example:
        // int activeDrivers = driverService.countActiveDriversInArea(surge.getArea());
        // int activeRides = rideService.countActiveRidesInArea(surge.getArea());

        // For now, simulate with random data (for demonstration)
        int activeDrivers = simulateActiveDrivers();
        int activeRides = simulateActiveRides();

        log.debug("Updating surge for area: {}, drivers: {}, rides: {}",
                  surge.getAreaName(), activeDrivers, activeRides);

        pricingService.updateSurgePricing(
                surge.getAreaName(),
                surge.getCityCode(),
                activeRides,
                activeDrivers,
                surge.getArea()
        );
    }

    /**
     * Create surge pricing for a new area
     */
    public SurgePricing createSurgeArea(
            String areaName,
            String cityCode,
            double[] coordinates // [minLon, minLat, maxLon, maxLat]
    ) {
        log.info("Creating new surge area: {} in city: {}", areaName, cityCode);

        // Create polygon from coordinates
        Polygon polygon = createPolygon(coordinates);

        // Initial values
        int initialDrivers = 10;
        int initialRides = 10;

        return pricingService.updateSurgePricing(
                areaName,
                cityCode,
                initialRides,
                initialDrivers,
                polygon
        );
    }

    /**
     * Create a polygon from coordinate bounds
     */
    private Polygon createPolygon(double[] coords) {
        Coordinate[] coordinates = new Coordinate[]{
                new Coordinate(coords[0], coords[1]), // minLon, minLat
                new Coordinate(coords[2], coords[1]), // maxLon, minLat
                new Coordinate(coords[2], coords[3]), // maxLon, maxLat
                new Coordinate(coords[0], coords[3]), // minLon, maxLat
                new Coordinate(coords[0], coords[1])  // close the polygon
        };
        return geometryFactory.createPolygon(coordinates);
    }

    /**
     * Simulate active drivers (replace with actual service call)
     */
    private int simulateActiveDrivers() {
        return 5 + random.nextInt(20); // 5-25 drivers
    }

    /**
     * Simulate active rides (replace with actual service call)
     */
    private int simulateActiveRides() {
        return 3 + random.nextInt(30); // 3-33 rides
    }

    /**
     * Manually trigger surge update for testing
     */
    public void triggerSurgeUpdate(String areaName, String cityCode, int activeRides, int activeDrivers) {
        log.info("Manual surge update triggered: area={}, rides={}, drivers={}",
                 areaName, activeRides, activeDrivers);

        surgePricingRepository.findByAreaNameAndCity(areaName, cityCode, LocalDateTime.now())
                .ifPresent(surge -> pricingService.updateSurgePricing(
                        areaName,
                        cityCode,
                        activeRides,
                        activeDrivers,
                        surge.getArea()
                ));
    }
}

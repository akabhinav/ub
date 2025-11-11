package com.uber.driver.service;

import com.uber.common.enums.DriverStatus;
import com.uber.common.enums.VehicleType;
import com.uber.driver.dto.DriverProfileDTO;
import com.uber.driver.dto.DriverRegistrationRequest;
import com.uber.driver.dto.LocationUpdateRequest;
import com.uber.driver.dto.NearbyDriversRequest;
import com.uber.driver.entity.Driver;
import com.uber.driver.entity.DriverDocument;
import com.uber.driver.repository.DriverDocumentRepository;
import com.uber.driver.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DriverService {

    private final DriverRepository driverRepository;
    private final DriverDocumentRepository driverDocumentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // GeometryFactory with SRID 4326 (WGS84 - standard GPS coordinates)
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    /**
     * Register a new driver
     */
    @Transactional
    public DriverProfileDTO registerDriver(DriverRegistrationRequest request) {
        log.info("Registering new driver for userId: {}", request.getUserId());

        // Check if driver already exists
        if (driverRepository.findByUserId(request.getUserId()).isPresent()) {
            throw new IllegalArgumentException("Driver already exists for userId: " + request.getUserId());
        }

        if (driverRepository.findByLicenseNumber(request.getLicenseNumber()).isPresent()) {
            throw new IllegalArgumentException("License number already registered: " + request.getLicenseNumber());
        }

        if (driverRepository.findByVehiclePlate(request.getVehiclePlate()).isPresent()) {
            throw new IllegalArgumentException("Vehicle plate already registered: " + request.getVehiclePlate());
        }

        // Create driver entity
        Driver driver = Driver.builder()
                .userId(request.getUserId())
                .licenseNumber(request.getLicenseNumber())
                .licenseExpiry(request.getLicenseExpiry())
                .vehicleId(request.getVehicleId())
                .vehicleType(request.getVehicleType())
                .vehicleModel(request.getVehicleModel())
                .vehiclePlate(request.getVehiclePlate())
                .vehicleYear(request.getVehicleYear())
                .vehicleColor(request.getVehicleColor())
                .bankAccountInfo(request.getBankAccountInfo())
                .status(DriverStatus.OFFLINE)
                .isVerified(false)
                .build();

        // Add documents if provided
        if (request.getDocuments() != null && !request.getDocuments().isEmpty()) {
            for (DriverRegistrationRequest.DocumentUploadRequest docReq : request.getDocuments()) {
                DriverDocument document = DriverDocument.builder()
                        .documentType(docReq.getDocumentType())
                        .documentUrl(docReq.getDocumentUrl())
                        .verified(false)
                        .build();
                driver.addDocument(document);
            }
        }

        Driver savedDriver = driverRepository.save(driver);

        // Publish driver registration event to Kafka
        publishDriverEvent("driver.registered", savedDriver);

        log.info("Driver registered successfully with ID: {}", savedDriver.getId());
        return convertToDTO(savedDriver);
    }

    /**
     * Get driver by ID (with caching)
     */
    @Cacheable(value = "drivers", key = "#driverId")
    @Transactional(readOnly = true)
    public DriverProfileDTO getDriverById(Long driverId) {
        log.info("Fetching driver with ID: {}", driverId);
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found with ID: " + driverId));
        return convertToDTO(driver);
    }

    /**
     * Update driver status
     */
    @Transactional
    @CacheEvict(value = {"drivers", "availableDrivers"}, key = "#driverId")
    public DriverProfileDTO updateDriverStatus(Long driverId, DriverStatus newStatus) {
        log.info("Updating driver {} status to {}", driverId, newStatus);

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found with ID: " + driverId));

        DriverStatus oldStatus = driver.getStatus();
        driver.setStatus(newStatus);
        driver.setUpdatedAt(LocalDateTime.now());

        Driver updatedDriver = driverRepository.save(driver);

        // Publish status change event
        publishDriverStatusChangeEvent(updatedDriver, oldStatus, newStatus);

        log.info("Driver {} status updated from {} to {}", driverId, oldStatus, newStatus);
        return convertToDTO(updatedDriver);
    }

    /**
     * Update driver location (optimized for high-frequency updates)
     */
    @Transactional
    @CacheEvict(value = "drivers", key = "#driverId")
    public void updateLocation(Long driverId, LocationUpdateRequest request) {
        log.debug("Updating location for driver {}: ({}, {})",
                 driverId, request.getLatitude(), request.getLongitude());

        // Use optimized native query update instead of loading entire entity
        int updated = driverRepository.updateDriverLocation(
                driverId,
                request.getLatitude(),
                request.getLongitude(),
                LocalDateTime.now()
        );

        if (updated == 0) {
            throw new IllegalArgumentException("Driver not found with ID: " + driverId);
        }

        // Publish location update event for real-time tracking
        publishLocationUpdateEvent(driverId, request);
    }

    /**
     * Find nearby drivers using geospatial queries (optimized for 9M+ drivers)
     */
    @Transactional(readOnly = true)
    public List<DriverProfileDTO> getNearbyDrivers(NearbyDriversRequest request) {
        log.info("Finding nearby drivers at ({}, {}) within {} meters, vehicleType: {}",
                request.getLatitude(), request.getLongitude(),
                request.getRadiusMeters(), request.getVehicleType());

        List<Driver> nearbyDrivers;

        if (request.getVehicleType() != null) {
            // Find drivers with specific vehicle type
            nearbyDrivers = driverRepository.findNearbyDrivers(
                    request.getLatitude(),
                    request.getLongitude(),
                    request.getRadiusMeters(),
                    DriverStatus.AVAILABLE.name(),
                    request.getVehicleType().name(),
                    request.getLimit()
            );
        } else {
            // Find drivers with any vehicle type
            nearbyDrivers = driverRepository.findNearbyDriversAnyType(
                    request.getLatitude(),
                    request.getLongitude(),
                    request.getRadiusMeters(),
                    DriverStatus.AVAILABLE.name(),
                    request.getLimit()
            );
        }

        log.info("Found {} nearby drivers", nearbyDrivers.size());
        return nearbyDrivers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all available drivers (cached for performance)
     */
    @Cacheable(value = "availableDrivers")
    @Transactional(readOnly = true)
    public List<DriverProfileDTO> getAvailableDrivers() {
        log.info("Fetching all available drivers");
        List<Driver> drivers = driverRepository.findAvailableDrivers(DriverStatus.AVAILABLE);
        return drivers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Verify driver (admin operation)
     */
    @Transactional
    @CacheEvict(value = {"drivers", "availableDrivers"}, key = "#driverId")
    public DriverProfileDTO verifyDriver(Long driverId, Long verifiedBy) {
        log.info("Verifying driver {} by admin {}", driverId, verifiedBy);

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found with ID: " + driverId));

        // Check if all required documents are verified
        List<DriverDocument> documents = driverDocumentRepository.findByDriverId(driverId);
        long verifiedDocsCount = documents.stream().filter(DriverDocument::getVerified).count();

        if (verifiedDocsCount < 3) { // Assuming minimum 3 documents required
            log.warn("Cannot verify driver {}. Only {} documents verified", driverId, verifiedDocsCount);
            throw new IllegalStateException("All required documents must be verified before driver verification");
        }

        driver.setIsVerified(true);
        driver.setUpdatedAt(LocalDateTime.now());

        Driver verifiedDriver = driverRepository.save(driver);

        // Publish driver verified event
        publishDriverEvent("driver.verified", verifiedDriver);

        log.info("Driver {} verified successfully", driverId);
        return convertToDTO(verifiedDriver);
    }

    /**
     * Verify driver document
     */
    @Transactional
    public void verifyDocument(Long documentId, Long verifiedBy, boolean approved, String rejectionReason) {
        log.info("Verifying document {} by admin {}, approved: {}", documentId, verifiedBy, approved);

        DriverDocument document = driverDocumentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        document.setVerified(approved);
        document.setVerifiedAt(LocalDateTime.now());
        document.setVerifiedBy(verifiedBy);
        document.setUpdatedAt(LocalDateTime.now());

        if (!approved && rejectionReason != null) {
            document.setRejectionReason(rejectionReason);
        }

        driverDocumentRepository.save(document);

        // Evict driver cache
        evictDriverCache(document.getDriver().getId());

        log.info("Document {} verification completed", documentId);
    }

    /**
     * Get driver statistics
     */
    @Transactional(readOnly = true)
    public DriverStatistics getDriverStatistics() {
        long totalDrivers = driverRepository.count();
        long availableDrivers = driverRepository.countByStatus(DriverStatus.AVAILABLE);
        long busyDrivers = driverRepository.countByStatus(DriverStatus.BUSY);
        long offlineDrivers = driverRepository.countByStatus(DriverStatus.OFFLINE);

        return DriverStatistics.builder()
                .totalDrivers(totalDrivers)
                .availableDrivers(availableDrivers)
                .busyDrivers(busyDrivers)
                .offlineDrivers(offlineDrivers)
                .build();
    }

    /**
     * Helper method to convert entity to DTO
     */
    private DriverProfileDTO convertToDTO(Driver driver) {
        List<DriverProfileDTO.DocumentDTO> documentDTOs = driver.getDocuments().stream()
                .map(doc -> DriverProfileDTO.DocumentDTO.builder()
                        .id(doc.getId())
                        .documentType(doc.getDocumentType())
                        .documentUrl(doc.getDocumentUrl())
                        .verified(doc.getVerified())
                        .verifiedAt(doc.getVerifiedAt())
                        .rejectionReason(doc.getRejectionReason())
                        .build())
                .collect(Collectors.toList());

        return DriverProfileDTO.builder()
                .id(driver.getId())
                .userId(driver.getUserId())
                .licenseNumber(driver.getLicenseNumber())
                .licenseExpiry(driver.getLicenseExpiry())
                .vehicleId(driver.getVehicleId())
                .vehicleType(driver.getVehicleType())
                .vehicleModel(driver.getVehicleModel())
                .vehiclePlate(driver.getVehiclePlate())
                .vehicleYear(driver.getVehicleYear())
                .vehicleColor(driver.getVehicleColor())
                .status(driver.getStatus())
                .rating(driver.getRating())
                .totalTrips(driver.getTotalTrips())
                .isVerified(driver.getIsVerified())
                .currentLatitude(driver.getCurrentLatitude())
                .currentLongitude(driver.getCurrentLongitude())
                .lastLocationUpdate(driver.getLastLocationUpdate())
                .createdAt(driver.getCreatedAt())
                .updatedAt(driver.getUpdatedAt())
                .documents(documentDTOs)
                .build();
    }

    /**
     * Publish driver event to Kafka
     */
    private void publishDriverEvent(String eventType, Driver driver) {
        try {
            kafkaTemplate.send("driver-events", eventType, driver);
            log.debug("Published {} event for driver {}", eventType, driver.getId());
        } catch (Exception e) {
            log.error("Failed to publish driver event: {}", eventType, e);
        }
    }

    /**
     * Publish driver status change event
     */
    private void publishDriverStatusChangeEvent(Driver driver, DriverStatus oldStatus, DriverStatus newStatus) {
        try {
            DriverStatusChangeEvent event = DriverStatusChangeEvent.builder()
                    .driverId(driver.getId())
                    .oldStatus(oldStatus)
                    .newStatus(newStatus)
                    .timestamp(LocalDateTime.now())
                    .build();
            kafkaTemplate.send("driver-status-events", driver.getId().toString(), event);
            log.debug("Published status change event for driver {}", driver.getId());
        } catch (Exception e) {
            log.error("Failed to publish status change event", e);
        }
    }

    /**
     * Publish location update event
     */
    private void publishLocationUpdateEvent(Long driverId, LocationUpdateRequest request) {
        try {
            DriverLocationEvent event = DriverLocationEvent.builder()
                    .driverId(driverId)
                    .latitude(request.getLatitude())
                    .longitude(request.getLongitude())
                    .timestamp(LocalDateTime.now())
                    .build();
            kafkaTemplate.send("driver-location-events", driverId.toString(), event);
        } catch (Exception e) {
            log.error("Failed to publish location update event", e);
        }
    }

    /**
     * Evict driver from cache
     */
    @CacheEvict(value = "drivers", key = "#driverId")
    public void evictDriverCache(Long driverId) {
        log.debug("Evicted driver {} from cache", driverId);
    }

    // Event classes for Kafka
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DriverStatusChangeEvent {
        private Long driverId;
        private DriverStatus oldStatus;
        private DriverStatus newStatus;
        private LocalDateTime timestamp;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DriverLocationEvent {
        private Long driverId;
        private Double latitude;
        private Double longitude;
        private LocalDateTime timestamp;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DriverStatistics {
        private Long totalDrivers;
        private Long availableDrivers;
        private Long busyDrivers;
        private Long offlineDrivers;
    }
}

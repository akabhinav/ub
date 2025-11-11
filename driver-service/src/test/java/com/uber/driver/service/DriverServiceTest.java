package com.uber.driver.service;

import com.uber.common.enums.DriverStatus;
import com.uber.common.enums.VehicleType;
import com.uber.driver.dto.DriverProfileDTO;
import com.uber.driver.dto.DriverRegistrationRequest;
import com.uber.driver.dto.LocationUpdateRequest;
import com.uber.driver.dto.NearbyDriversRequest;
import com.uber.driver.entity.Driver;
import com.uber.driver.repository.DriverDocumentRepository;
import com.uber.driver.repository.DriverRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private DriverDocumentRepository driverDocumentRepository;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private DriverService driverService;

    private Driver mockDriver;
    private DriverRegistrationRequest registrationRequest;

    @BeforeEach
    void setUp() {
        // Setup mock driver
        mockDriver = Driver.builder()
                .id(1L)
                .userId(12345L)
                .licenseNumber("DL123456")
                .licenseExpiry(LocalDate.now().plusYears(2))
                .vehicleType(VehicleType.SEDAN)
                .vehicleModel("Toyota Camry")
                .vehiclePlate("ABC123")
                .vehicleYear(2022)
                .vehicleColor("Silver")
                .status(DriverStatus.OFFLINE)
                .rating(BigDecimal.valueOf(4.5))
                .totalTrips(100L)
                .isVerified(false)
                .currentLatitude(37.7749)
                .currentLongitude(-122.4194)
                .documents(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Setup registration request
        registrationRequest = DriverRegistrationRequest.builder()
                .userId(12345L)
                .licenseNumber("DL123456")
                .licenseExpiry(LocalDate.now().plusYears(2))
                .vehicleType(VehicleType.SEDAN)
                .vehicleModel("Toyota Camry")
                .vehiclePlate("ABC123")
                .vehicleYear(2022)
                .vehicleColor("Silver")
                .build();
    }

    @Test
    void testRegisterDriver_Success() {
        // Arrange
        when(driverRepository.findByUserId(anyLong())).thenReturn(Optional.empty());
        when(driverRepository.findByLicenseNumber(anyString())).thenReturn(Optional.empty());
        when(driverRepository.findByVehiclePlate(anyString())).thenReturn(Optional.empty());
        when(driverRepository.save(any(Driver.class))).thenReturn(mockDriver);
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(null);

        // Act
        DriverProfileDTO result = driverService.registerDriver(registrationRequest);

        // Assert
        assertNotNull(result);
        assertEquals(mockDriver.getId(), result.getId());
        assertEquals(mockDriver.getUserId(), result.getUserId());
        assertEquals(mockDriver.getLicenseNumber(), result.getLicenseNumber());
        verify(driverRepository, times(1)).save(any(Driver.class));
        verify(kafkaTemplate, times(1)).send(eq("driver-events"), anyString(), any());
    }

    @Test
    void testRegisterDriver_DuplicateUserId() {
        // Arrange
        when(driverRepository.findByUserId(anyLong())).thenReturn(Optional.of(mockDriver));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            driverService.registerDriver(registrationRequest);
        });
        verify(driverRepository, never()).save(any(Driver.class));
    }

    @Test
    void testGetDriverById_Success() {
        // Arrange
        when(driverRepository.findById(1L)).thenReturn(Optional.of(mockDriver));

        // Act
        DriverProfileDTO result = driverService.getDriverById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(12345L, result.getUserId());
        verify(driverRepository, times(1)).findById(1L);
    }

    @Test
    void testGetDriverById_NotFound() {
        // Arrange
        when(driverRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            driverService.getDriverById(999L);
        });
    }

    @Test
    void testUpdateDriverStatus_Success() {
        // Arrange
        when(driverRepository.findById(1L)).thenReturn(Optional.of(mockDriver));
        when(driverRepository.save(any(Driver.class))).thenReturn(mockDriver);
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(null);

        // Act
        DriverProfileDTO result = driverService.updateDriverStatus(1L, DriverStatus.AVAILABLE);

        // Assert
        assertNotNull(result);
        assertEquals(DriverStatus.AVAILABLE, mockDriver.getStatus());
        verify(driverRepository, times(1)).save(any(Driver.class));
        verify(kafkaTemplate, times(1)).send(eq("driver-status-events"), anyString(), any());
    }

    @Test
    void testUpdateLocation_Success() {
        // Arrange
        LocationUpdateRequest locationRequest = LocationUpdateRequest.builder()
                .latitude(37.7749)
                .longitude(-122.4194)
                .build();
        when(driverRepository.updateDriverLocation(anyLong(), anyDouble(), anyDouble(), any(LocalDateTime.class)))
                .thenReturn(1);
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(null);

        // Act
        assertDoesNotThrow(() -> {
            driverService.updateLocation(1L, locationRequest);
        });

        // Assert
        verify(driverRepository, times(1))
                .updateDriverLocation(anyLong(), anyDouble(), anyDouble(), any(LocalDateTime.class));
        verify(kafkaTemplate, times(1)).send(eq("driver-location-events"), anyString(), any());
    }

    @Test
    void testUpdateLocation_DriverNotFound() {
        // Arrange
        LocationUpdateRequest locationRequest = LocationUpdateRequest.builder()
                .latitude(37.7749)
                .longitude(-122.4194)
                .build();
        when(driverRepository.updateDriverLocation(anyLong(), anyDouble(), anyDouble(), any(LocalDateTime.class)))
                .thenReturn(0);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            driverService.updateLocation(999L, locationRequest);
        });
    }

    @Test
    void testGetNearbyDrivers_WithVehicleType() {
        // Arrange
        NearbyDriversRequest request = NearbyDriversRequest.builder()
                .latitude(37.7749)
                .longitude(-122.4194)
                .radiusMeters(5000.0)
                .vehicleType(VehicleType.SEDAN)
                .limit(10)
                .build();

        List<Driver> nearbyDrivers = Arrays.asList(mockDriver);
        when(driverRepository.findNearbyDrivers(
                anyDouble(), anyDouble(), anyDouble(), anyString(), anyString(), anyInt()))
                .thenReturn(nearbyDrivers);

        // Act
        List<DriverProfileDTO> result = driverService.getNearbyDrivers(request);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(driverRepository, times(1))
                .findNearbyDrivers(anyDouble(), anyDouble(), anyDouble(), anyString(), anyString(), anyInt());
    }

    @Test
    void testGetNearbyDrivers_AnyVehicleType() {
        // Arrange
        NearbyDriversRequest request = NearbyDriversRequest.builder()
                .latitude(37.7749)
                .longitude(-122.4194)
                .radiusMeters(5000.0)
                .limit(10)
                .build();

        List<Driver> nearbyDrivers = Arrays.asList(mockDriver);
        when(driverRepository.findNearbyDriversAnyType(
                anyDouble(), anyDouble(), anyDouble(), anyString(), anyInt()))
                .thenReturn(nearbyDrivers);

        // Act
        List<DriverProfileDTO> result = driverService.getNearbyDrivers(request);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(driverRepository, times(1))
                .findNearbyDriversAnyType(anyDouble(), anyDouble(), anyDouble(), anyString(), anyInt());
    }

    @Test
    void testGetAvailableDrivers() {
        // Arrange
        List<Driver> availableDrivers = Arrays.asList(mockDriver);
        when(driverRepository.findAvailableDrivers(DriverStatus.AVAILABLE))
                .thenReturn(availableDrivers);

        // Act
        List<DriverProfileDTO> result = driverService.getAvailableDrivers();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(driverRepository, times(1)).findAvailableDrivers(DriverStatus.AVAILABLE);
    }

    @Test
    void testVerifyDriver_Success() {
        // Arrange
        mockDriver.setIsVerified(false);
        when(driverRepository.findById(1L)).thenReturn(Optional.of(mockDriver));
        when(driverDocumentRepository.findByDriverId(1L)).thenReturn(Arrays.asList(
                createMockDocument(true),
                createMockDocument(true),
                createMockDocument(true)
        ));
        when(driverRepository.save(any(Driver.class))).thenReturn(mockDriver);
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(null);

        // Act
        DriverProfileDTO result = driverService.verifyDriver(1L, 99999L);

        // Assert
        assertNotNull(result);
        assertTrue(mockDriver.getIsVerified());
        verify(driverRepository, times(1)).save(any(Driver.class));
        verify(kafkaTemplate, times(1)).send(eq("driver-events"), anyString(), any());
    }

    @Test
    void testVerifyDriver_InsufficientDocuments() {
        // Arrange
        when(driverRepository.findById(1L)).thenReturn(Optional.of(mockDriver));
        when(driverDocumentRepository.findByDriverId(1L)).thenReturn(Arrays.asList(
                createMockDocument(true),
                createMockDocument(true)
        ));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            driverService.verifyDriver(1L, 99999L);
        });
        verify(driverRepository, never()).save(any(Driver.class));
    }

    @Test
    void testGetDriverStatistics() {
        // Arrange
        when(driverRepository.count()).thenReturn(9000000L);
        when(driverRepository.countByStatus(DriverStatus.AVAILABLE)).thenReturn(150000L);
        when(driverRepository.countByStatus(DriverStatus.BUSY)).thenReturn(50000L);
        when(driverRepository.countByStatus(DriverStatus.OFFLINE)).thenReturn(8800000L);

        // Act
        DriverService.DriverStatistics stats = driverService.getDriverStatistics();

        // Assert
        assertNotNull(stats);
        assertEquals(9000000L, stats.getTotalDrivers());
        assertEquals(150000L, stats.getAvailableDrivers());
        assertEquals(50000L, stats.getBusyDrivers());
        assertEquals(8800000L, stats.getOfflineDrivers());
    }

    // Helper method to create mock documents
    private com.uber.driver.entity.DriverDocument createMockDocument(boolean verified) {
        return com.uber.driver.entity.DriverDocument.builder()
                .id(1L)
                .documentType("DRIVERS_LICENSE")
                .documentUrl("https://example.com/doc.jpg")
                .verified(verified)
                .build();
    }
}

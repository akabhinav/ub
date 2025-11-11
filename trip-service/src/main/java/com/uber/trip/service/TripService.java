package com.uber.trip.service;

import com.uber.common.enums.RideStatus;
import com.uber.trip.dto.*;
import com.uber.trip.entity.Trip;
import com.uber.trip.entity.TripLocation;
import com.uber.trip.event.TripEvent;
import com.uber.trip.event.TripEventPublisher;
import com.uber.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {

    private final TripRepository tripRepository;
    private final TripEventPublisher eventPublisher;

    /**
     * Create a new trip
     */
    @Transactional
    public TripResponse createTrip(CreateTripRequest request) {
        log.info("Creating trip for rider: {} with request ID: {}", request.getRiderId(), request.getRideRequestId());

        // Check if trip already exists for this ride request
        tripRepository.findByRideRequestId(request.getRideRequestId())
            .ifPresent(trip -> {
                throw new IllegalStateException("Trip already exists for ride request: " + request.getRideRequestId());
            });

        Trip trip = Trip.builder()
            .riderId(request.getRiderId())
            .rideRequestId(request.getRideRequestId())
            .pickupLocation(request.getPickupLocation())
            .dropoffLocation(request.getDropoffLocation())
            .vehicleType(request.getVehicleType())
            .estimatedFare(request.getEstimatedFare())
            .status(RideStatus.REQUESTED)
            .requestedAt(LocalDateTime.now())
            .build();

        trip = tripRepository.save(trip);

        // Publish event
        publishEvent("TRIP_CREATED", trip, null);

        return mapToResponse(trip);
    }

    /**
     * Accept trip by driver
     */
    @Transactional
    public TripResponse acceptTrip(Long tripId, Long driverId) {
        log.info("Driver {} accepting trip: {}", driverId, tripId);

        Trip trip = getTripWithLock(tripId);
        RideStatus previousStatus = trip.getStatus();

        // Validate state transition
        validateStateTransition(trip.getStatus(), RideStatus.DRIVER_ASSIGNED);

        trip.setDriverId(driverId);
        trip.setStatus(RideStatus.DRIVER_ASSIGNED);
        trip.setAcceptedAt(LocalDateTime.now());

        trip = tripRepository.save(trip);

        // Publish event
        publishEvent("TRIP_ACCEPTED", trip, previousStatus);

        return mapToResponse(trip);
    }

    /**
     * Driver arrived at pickup location
     */
    @Transactional
    public TripResponse driverArrived(Long tripId, TripLocation currentLocation) {
        log.info("Driver arrived at pickup location for trip: {}", tripId);

        Trip trip = getTripWithLock(tripId);
        RideStatus previousStatus = trip.getStatus();

        // Validate state transition
        validateStateTransition(trip.getStatus(), RideStatus.DRIVER_ARRIVED);

        trip.setStatus(RideStatus.DRIVER_ARRIVED);
        trip.setArrivedAt(LocalDateTime.now());
        if (currentLocation != null) {
            trip.setActualPickupLocation(currentLocation);
        }

        trip = tripRepository.save(trip);

        // Publish event
        publishEvent("DRIVER_ARRIVED", trip, previousStatus);

        return mapToResponse(trip);
    }

    /**
     * Start trip
     */
    @Transactional
    public TripResponse startTrip(Long tripId, TripLocation pickupLocation) {
        log.info("Starting trip: {}", tripId);

        Trip trip = getTripWithLock(tripId);
        RideStatus previousStatus = trip.getStatus();

        // Validate state transition
        validateStateTransition(trip.getStatus(), RideStatus.IN_PROGRESS);

        trip.setStatus(RideStatus.IN_PROGRESS);
        trip.setStartedAt(LocalDateTime.now());
        if (pickupLocation != null) {
            trip.setActualPickupLocation(pickupLocation);
        }

        trip = tripRepository.save(trip);

        // Publish event
        publishEvent("TRIP_STARTED", trip, previousStatus);

        return mapToResponse(trip);
    }

    /**
     * Complete trip
     */
    @Transactional
    public TripResponse completeTrip(Long tripId, TripStatusUpdate update) {
        log.info("Completing trip: {}", tripId);

        Trip trip = getTripWithLock(tripId);
        RideStatus previousStatus = trip.getStatus();

        // Validate state transition
        validateStateTransition(trip.getStatus(), RideStatus.COMPLETED);

        trip.setStatus(RideStatus.COMPLETED);
        trip.setCompletedAt(LocalDateTime.now());

        if (update.getCurrentLocation() != null) {
            trip.setActualDropoffLocation(update.getCurrentLocation());
        }
        if (update.getActualFare() != null) {
            trip.setActualFare(update.getActualFare());
        }
        if (update.getDistance() != null) {
            trip.setDistance(update.getDistance());
        }
        if (update.getDuration() != null) {
            trip.setDuration(update.getDuration());
        }

        trip = tripRepository.save(trip);

        // Publish event
        publishEvent("TRIP_COMPLETED", trip, previousStatus);

        return mapToResponse(trip);
    }

    /**
     * Cancel trip
     */
    @Transactional
    public TripResponse cancelTrip(Long tripId, TripStatusUpdate update) {
        log.info("Cancelling trip: {} by: {}", tripId, update.getCancelledBy());

        Trip trip = getTripWithLock(tripId);
        RideStatus previousStatus = trip.getStatus();

        // Determine cancellation status based on who cancelled
        RideStatus cancellationStatus = switch (update.getCancelledBy()) {
            case "RIDER" -> RideStatus.CANCELLED_BY_RIDER;
            case "DRIVER" -> RideStatus.CANCELLED_BY_DRIVER;
            case "SYSTEM" -> RideStatus.CANCELLED_BY_SYSTEM;
            default -> throw new IllegalArgumentException("Invalid cancelledBy value: " + update.getCancelledBy());
        };

        // Validate state transition
        validateCancellationTransition(trip.getStatus());

        trip.setStatus(cancellationStatus);
        trip.setCancelledAt(LocalDateTime.now());
        trip.setCancellationReason(update.getCancellationReason());
        trip.setCancelledBy(update.getCancelledBy());

        trip = tripRepository.save(trip);

        // Publish event
        publishEvent("TRIP_CANCELLED", trip, previousStatus);

        return mapToResponse(trip);
    }

    /**
     * Get trip by ID
     */
    @Transactional(readOnly = true)
    public TripResponse getTrip(Long tripId) {
        Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
        return mapToResponse(trip);
    }

    /**
     * Get trip history for rider
     */
    @Transactional(readOnly = true)
    public TripHistoryResponse getTripHistory(Long riderId) {
        List<Trip> trips = tripRepository.findByRiderIdOrderByRequestedAtDesc(riderId);
        Object[] stats = tripRepository.getTripStatisticsByRiderId(riderId);

        return buildHistoryResponse(trips, stats);
    }

    /**
     * Get trip history for driver
     */
    @Transactional(readOnly = true)
    public TripHistoryResponse getDriverTripHistory(Long driverId) {
        List<Trip> trips = tripRepository.findByDriverIdOrderByRequestedAtDesc(driverId);
        Object[] stats = tripRepository.getTripStatisticsByDriverId(driverId);

        return buildHistoryResponse(trips, stats);
    }

    /**
     * Get active trips
     */
    @Transactional(readOnly = true)
    public List<TripResponse> getActiveTrips() {
        return tripRepository.findActiveTrips().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get active trips by rider
     */
    @Transactional(readOnly = true)
    public List<TripResponse> getActiveTripsByRider(Long riderId) {
        return tripRepository.findActiveTripsByRiderId(riderId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get active trips by driver
     */
    @Transactional(readOnly = true)
    public List<TripResponse> getActiveTripsByDriver(Long driverId) {
        return tripRepository.findActiveTripsByDriverId(driverId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Update trip location (for tracking)
     */
    @Transactional
    public void updateTripLocation(Long tripId, TripLocation location) {
        log.debug("Updating location for trip: {}", tripId);

        Trip trip = getTripWithLock(tripId);

        // Update route or store location based on status
        if (trip.getStatus() == RideStatus.IN_PROGRESS) {
            // Here you could update the route with the new location
            // For now, we'll just log it
            log.debug("Updated location for trip {}: lat={}, lon={}",
                tripId, location.getLatitude(), location.getLongitude());
        }
    }

    // Helper methods

    private Trip getTripWithLock(Long tripId) {
        return tripRepository.findByIdWithLock(tripId)
            .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
    }

    private void validateStateTransition(RideStatus currentStatus, RideStatus newStatus) {
        List<RideStatus> validTransitions = getValidTransitions(currentStatus);
        if (!validTransitions.contains(newStatus)) {
            throw new IllegalStateException(
                String.format("Invalid state transition from %s to %s", currentStatus, newStatus));
        }
    }

    private void validateCancellationTransition(RideStatus currentStatus) {
        // Can't cancel if already completed or cancelled
        List<RideStatus> nonCancellableStatuses = Arrays.asList(
            RideStatus.COMPLETED,
            RideStatus.CANCELLED_BY_RIDER,
            RideStatus.CANCELLED_BY_DRIVER,
            RideStatus.CANCELLED_BY_SYSTEM
        );

        if (nonCancellableStatuses.contains(currentStatus)) {
            throw new IllegalStateException("Cannot cancel trip in status: " + currentStatus);
        }
    }

    private List<RideStatus> getValidTransitions(RideStatus currentStatus) {
        return switch (currentStatus) {
            case REQUESTED -> Arrays.asList(RideStatus.SEARCHING_DRIVER, RideStatus.DRIVER_ASSIGNED);
            case SEARCHING_DRIVER -> Arrays.asList(RideStatus.DRIVER_ASSIGNED, RideStatus.NO_DRIVER_AVAILABLE);
            case DRIVER_ASSIGNED -> Arrays.asList(RideStatus.DRIVER_ARRIVED);
            case DRIVER_ARRIVED -> Arrays.asList(RideStatus.PICKUP_CONFIRMED, RideStatus.IN_PROGRESS);
            case PICKUP_CONFIRMED -> Arrays.asList(RideStatus.IN_PROGRESS);
            case IN_PROGRESS -> Arrays.asList(RideStatus.COMPLETED);
            case COMPLETED -> Arrays.asList(RideStatus.PAYMENT_PENDING);
            case PAYMENT_PENDING -> Arrays.asList(RideStatus.COMPLETED, RideStatus.PAYMENT_FAILED);
            default -> Arrays.asList();
        };
    }

    private void publishEvent(String eventType, Trip trip, RideStatus previousStatus) {
        TripEvent event = TripEvent.builder()
            .eventType(eventType)
            .tripId(trip.getId())
            .riderId(trip.getRiderId())
            .driverId(trip.getDriverId())
            .rideRequestId(trip.getRideRequestId())
            .status(trip.getStatus())
            .previousStatus(previousStatus)
            .actualFare(trip.getActualFare())
            .distance(trip.getDistance())
            .duration(trip.getDuration())
            .cancellationReason(trip.getCancellationReason())
            .cancelledBy(trip.getCancelledBy())
            .timestamp(LocalDateTime.now())
            .build();

        eventPublisher.publishTripEvent(event);
    }

    private TripResponse mapToResponse(Trip trip) {
        return TripResponse.builder()
            .id(trip.getId())
            .riderId(trip.getRiderId())
            .driverId(trip.getDriverId())
            .rideRequestId(trip.getRideRequestId())
            .pickupLocation(trip.getPickupLocation())
            .dropoffLocation(trip.getDropoffLocation())
            .actualPickupLocation(trip.getActualPickupLocation())
            .actualDropoffLocation(trip.getActualDropoffLocation())
            .status(trip.getStatus())
            .vehicleType(trip.getVehicleType())
            .requestedAt(trip.getRequestedAt())
            .acceptedAt(trip.getAcceptedAt())
            .arrivedAt(trip.getArrivedAt())
            .startedAt(trip.getStartedAt())
            .completedAt(trip.getCompletedAt())
            .cancelledAt(trip.getCancelledAt())
            .cancellationReason(trip.getCancellationReason())
            .cancelledBy(trip.getCancelledBy())
            .estimatedFare(trip.getEstimatedFare())
            .actualFare(trip.getActualFare())
            .distance(trip.getDistance())
            .duration(trip.getDuration())
            .route(trip.getRoute())
            .createdAt(trip.getCreatedAt())
            .updatedAt(trip.getUpdatedAt())
            .build();
    }

    private TripHistoryResponse buildHistoryResponse(List<Trip> trips, Object[] stats) {
        List<TripResponse> tripResponses = trips.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());

        Long totalTrips = stats != null && stats[0] != null ? ((Number) stats[0]).longValue() : 0L;
        BigDecimal totalFare = stats != null && stats[1] != null ? (BigDecimal) stats[1] : BigDecimal.ZERO;
        BigDecimal averageFare = stats != null && stats[2] != null ? (BigDecimal) stats[2] : BigDecimal.ZERO;
        BigDecimal totalDistance = stats != null && stats.length > 3 && stats[3] != null ?
            (BigDecimal) stats[3] : BigDecimal.ZERO;

        return TripHistoryResponse.builder()
            .trips(tripResponses)
            .totalTrips(totalTrips)
            .totalFare(totalFare)
            .averageFare(averageFare)
            .totalDistance(totalDistance)
            .build();
    }
}

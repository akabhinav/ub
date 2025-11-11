package com.uber.trip.repository;

import com.uber.common.enums.RideStatus;
import com.uber.trip.entity.Trip;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    /**
     * Find trip by ID with pessimistic write lock for concurrent updates
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Trip t WHERE t.id = :id")
    Optional<Trip> findByIdWithLock(@Param("id") Long id);

    /**
     * Find all trips by rider ID
     */
    List<Trip> findByRiderIdOrderByRequestedAtDesc(Long riderId);

    /**
     * Find all trips by driver ID
     */
    List<Trip> findByDriverIdOrderByRequestedAtDesc(Long driverId);

    /**
     * Find trips by status
     */
    List<Trip> findByStatusOrderByRequestedAtDesc(RideStatus status);

    /**
     * Find active trips (not completed or cancelled)
     */
    @Query("SELECT t FROM Trip t WHERE t.status NOT IN " +
           "('COMPLETED', 'CANCELLED_BY_RIDER', 'CANCELLED_BY_DRIVER', 'CANCELLED_BY_SYSTEM') " +
           "ORDER BY t.requestedAt DESC")
    List<Trip> findActiveTrips();

    /**
     * Find active trips by rider ID
     */
    @Query("SELECT t FROM Trip t WHERE t.riderId = :riderId AND t.status NOT IN " +
           "('COMPLETED', 'CANCELLED_BY_RIDER', 'CANCELLED_BY_DRIVER', 'CANCELLED_BY_SYSTEM') " +
           "ORDER BY t.requestedAt DESC")
    List<Trip> findActiveTripsByRiderId(@Param("riderId") Long riderId);

    /**
     * Find active trips by driver ID
     */
    @Query("SELECT t FROM Trip t WHERE t.driverId = :driverId AND t.status NOT IN " +
           "('COMPLETED', 'CANCELLED_BY_RIDER', 'CANCELLED_BY_DRIVER', 'CANCELLED_BY_SYSTEM') " +
           "ORDER BY t.requestedAt DESC")
    List<Trip> findActiveTripsByDriverId(@Param("driverId") Long driverId);

    /**
     * Find trip by ride request ID
     */
    Optional<Trip> findByRideRequestId(Long rideRequestId);

    /**
     * Find trips by rider and date range
     */
    @Query("SELECT t FROM Trip t WHERE t.riderId = :riderId " +
           "AND t.requestedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY t.requestedAt DESC")
    List<Trip> findByRiderIdAndDateRange(
        @Param("riderId") Long riderId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find trips by driver and date range
     */
    @Query("SELECT t FROM Trip t WHERE t.driverId = :driverId " +
           "AND t.requestedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY t.requestedAt DESC")
    List<Trip> findByDriverIdAndDateRange(
        @Param("driverId") Long driverId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Get trip statistics for a rider
     */
    @Query("SELECT COUNT(t), SUM(t.actualFare), AVG(t.actualFare) FROM Trip t " +
           "WHERE t.riderId = :riderId AND t.status = 'COMPLETED'")
    Object[] getTripStatisticsByRiderId(@Param("riderId") Long riderId);

    /**
     * Get trip statistics for a driver
     */
    @Query("SELECT COUNT(t), SUM(t.actualFare), AVG(t.actualFare), SUM(t.distance) FROM Trip t " +
           "WHERE t.driverId = :driverId AND t.status = 'COMPLETED'")
    Object[] getTripStatisticsByDriverId(@Param("driverId") Long driverId);

    /**
     * Count active trips for a rider
     */
    @Query("SELECT COUNT(t) FROM Trip t WHERE t.riderId = :riderId AND t.status NOT IN " +
           "('COMPLETED', 'CANCELLED_BY_RIDER', 'CANCELLED_BY_DRIVER', 'CANCELLED_BY_SYSTEM')")
    Long countActiveTripsByRiderId(@Param("riderId") Long riderId);

    /**
     * Count active trips for a driver
     */
    @Query("SELECT COUNT(t) FROM Trip t WHERE t.driverId = :driverId AND t.status NOT IN " +
           "('COMPLETED', 'CANCELLED_BY_RIDER', 'CANCELLED_BY_DRIVER', 'CANCELLED_BY_SYSTEM')")
    Long countActiveTripsByDriverId(@Param("driverId") Long driverId);
}

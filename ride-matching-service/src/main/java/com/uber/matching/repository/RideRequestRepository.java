package com.uber.matching.repository;

import com.uber.matching.entity.RideRequest;
import com.uber.matching.entity.RideRequest.RideRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RideRequestRepository extends JpaRepository<RideRequest, Long> {

    Optional<RideRequest> findByIdAndStatus(Long id, RideRequestStatus status);

    List<RideRequest> findByRiderIdOrderByRequestedAtDesc(Long riderId);

    List<RideRequest> findByStatus(RideRequestStatus status);

    List<RideRequest> findByStatusAndRequestedAtBefore(RideRequestStatus status, LocalDateTime dateTime);

    Optional<RideRequest> findByRiderIdAndStatus(Long riderId, RideRequestStatus status);

    @Query("SELECT r FROM RideRequest r WHERE r.status = :status AND r.requestedAt < :expiryTime")
    List<RideRequest> findExpiredRequests(@Param("status") RideRequestStatus status,
                                         @Param("expiryTime") LocalDateTime expiryTime);

    @Query("SELECT r FROM RideRequest r WHERE r.matchedDriverId = :driverId AND r.status = :status")
    Optional<RideRequest> findByMatchedDriverIdAndStatus(@Param("driverId") Long driverId,
                                                         @Param("status") RideRequestStatus status);

    Long countByStatusAndRequestedAtAfter(RideRequestStatus status, LocalDateTime dateTime);
}

package com.uber.driver.repository;

import com.uber.driver.entity.DriverDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverDocumentRepository extends JpaRepository<DriverDocument, Long> {

    List<DriverDocument> findByDriverId(Long driverId);

    List<DriverDocument> findByDriverIdAndVerified(Long driverId, Boolean verified);

    Optional<DriverDocument> findByDriverIdAndDocumentType(Long driverId, String documentType);

    @Query("SELECT d FROM DriverDocument d WHERE d.driver.id = :driverId AND d.verified = false")
    List<DriverDocument> findPendingDocuments(@Param("driverId") Long driverId);

    @Query("SELECT COUNT(d) FROM DriverDocument d WHERE d.driver.id = :driverId AND d.verified = true")
    Long countVerifiedDocuments(@Param("driverId") Long driverId);

    @Query("SELECT COUNT(d) FROM DriverDocument d WHERE d.driver.id = :driverId AND d.verified = false")
    Long countPendingDocuments(@Param("driverId") Long driverId);

    @Query("SELECT d FROM DriverDocument d WHERE d.verified = false ORDER BY d.createdAt ASC")
    List<DriverDocument> findAllPendingDocuments();
}

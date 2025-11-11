package com.uber.payment.repository;

import com.uber.common.enums.PaymentStatus;
import com.uber.payment.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    Optional<TransactionEntity> findByTripId(Long tripId);

    List<TransactionEntity> findByRiderIdOrderByInitiatedAtDesc(Long riderId);

    List<TransactionEntity> findByDriverIdOrderByInitiatedAtDesc(Long driverId);

    List<TransactionEntity> findByStatus(PaymentStatus status);

    List<TransactionEntity> findByStatusAndPaymentMethodId(PaymentStatus status, Long paymentMethodId);

    Optional<TransactionEntity> findByIdempotencyKey(String idempotencyKey);

    boolean existsByTripIdAndStatus(Long tripId, PaymentStatus status);
}

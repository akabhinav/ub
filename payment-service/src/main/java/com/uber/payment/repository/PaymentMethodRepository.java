package com.uber.payment.repository;

import com.uber.common.enums.PaymentMethod;
import com.uber.payment.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethodEntity, Long> {

    List<PaymentMethodEntity> findByUserIdAndIsActiveTrue(Long userId);

    Optional<PaymentMethodEntity> findByUserIdAndIsDefaultTrueAndIsActiveTrue(Long userId);

    Optional<PaymentMethodEntity> findByIdAndUserId(Long id, Long userId);

    List<PaymentMethodEntity> findByUserIdAndMethodTypeAndIsActiveTrue(Long userId, PaymentMethod methodType);

    @Modifying
    @Query("UPDATE PaymentMethodEntity pm SET pm.isDefault = false WHERE pm.userId = :userId")
    void clearDefaultForUser(@Param("userId") Long userId);

    boolean existsByUserIdAndIsDefaultTrueAndIsActiveTrue(Long userId);
}

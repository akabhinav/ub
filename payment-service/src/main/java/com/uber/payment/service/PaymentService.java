package com.uber.payment.service;

import com.uber.common.enums.PaymentStatus;
import com.uber.common.exception.BusinessException;
import com.uber.common.exception.ResourceNotFoundException;
import com.uber.payment.dto.*;
import com.uber.payment.entity.PaymentMethodEntity;
import com.uber.payment.entity.TransactionEntity;
import com.uber.payment.gateway.GatewayResponse;
import com.uber.payment.gateway.PaymentGateway;
import com.uber.payment.repository.PaymentMethodRepository;
import com.uber.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final TransactionRepository transactionRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final Map<String, PaymentGateway> paymentGateways;

    private static final String IDEMPOTENCY_KEY_PREFIX = "payment:idempotency:";
    private static final long IDEMPOTENCY_EXPIRY_MINUTES = 24 * 60; // 24 hours
    private static final String PAYMENT_TOPIC = "payment-events";

    /**
     * Add a new payment method for a user
     */
    @Transactional
    public PaymentMethodEntity addPaymentMethod(AddPaymentMethodRequest request) {
        log.info("Adding payment method for user: {}", request.getUserId());

        // Validate payment method if it's a card with Stripe
        if (request.getStripePaymentMethodId() != null) {
            PaymentGateway gateway = getGateway("STRIPE");
            if (!gateway.validatePaymentMethod(request.getStripePaymentMethodId())) {
                throw new BusinessException("Invalid payment method");
            }
        }

        // If this should be default, clear existing defaults
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            paymentMethodRepository.clearDefaultForUser(request.getUserId());
        }

        // If no default exists and this is the first payment method, make it default
        if (!paymentMethodRepository.existsByUserIdAndIsDefaultTrueAndIsActiveTrue(request.getUserId())) {
            request.setIsDefault(true);
        }

        PaymentMethodEntity paymentMethod = PaymentMethodEntity.builder()
                .userId(request.getUserId())
                .methodType(request.getMethodType())
                .cardLast4(request.getCardLast4())
                .cardBrand(request.getCardBrand())
                .expiryMonth(request.getExpiryMonth())
                .expiryYear(request.getExpiryYear())
                .isDefault(Boolean.TRUE.equals(request.getIsDefault()))
                .isActive(true)
                .stripePaymentMethodId(request.getStripePaymentMethodId())
                .build();

        PaymentMethodEntity saved = paymentMethodRepository.save(paymentMethod);
        log.info("Payment method added successfully: id={}", saved.getId());

        // Publish event
        publishEvent("PAYMENT_METHOD_ADDED", saved.getUserId(), saved.getId());

        return saved;
    }

    /**
     * Remove (deactivate) a payment method
     */
    @Transactional
    public void removePaymentMethod(Long paymentMethodId, Long userId) {
        log.info("Removing payment method: id={}, userId={}", paymentMethodId, userId);

        PaymentMethodEntity paymentMethod = paymentMethodRepository.findByIdAndUserId(paymentMethodId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method not found"));

        paymentMethod.setIsActive(false);

        // If this was the default, make another method default
        if (Boolean.TRUE.equals(paymentMethod.getIsDefault())) {
            paymentMethod.setIsDefault(false);

            // Find another active method to set as default
            List<PaymentMethodEntity> activeMethods = paymentMethodRepository.findByUserIdAndIsActiveTrue(userId);
            if (!activeMethods.isEmpty() && !activeMethods.get(0).getId().equals(paymentMethodId)) {
                activeMethods.get(0).setIsDefault(true);
                paymentMethodRepository.save(activeMethods.get(0));
            }
        }

        paymentMethodRepository.save(paymentMethod);
        log.info("Payment method removed successfully");

        publishEvent("PAYMENT_METHOD_REMOVED", userId, paymentMethodId);
    }

    /**
     * Set a payment method as default for a user
     */
    @Transactional
    public void setDefaultPaymentMethod(Long paymentMethodId, Long userId) {
        log.info("Setting default payment method: id={}, userId={}", paymentMethodId, userId);

        PaymentMethodEntity paymentMethod = paymentMethodRepository.findByIdAndUserId(paymentMethodId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method not found"));

        if (!paymentMethod.getIsActive()) {
            throw new BusinessException("Cannot set inactive payment method as default");
        }

        // Clear existing defaults
        paymentMethodRepository.clearDefaultForUser(userId);

        // Set new default
        paymentMethod.setIsDefault(true);
        paymentMethodRepository.save(paymentMethod);

        log.info("Default payment method set successfully");
    }

    /**
     * Process a payment with idempotency support
     */
    @Transactional
    public PaymentResponse processPayment(ProcessPaymentRequest request) {
        log.info("Processing payment for trip: {}, idempotencyKey: {}", request.getTripId(), request.getIdempotencyKey());

        // Check idempotency - return existing transaction if already processed
        String idempotencyKey = IDEMPOTENCY_KEY_PREFIX + request.getIdempotencyKey();
        Long existingTransactionId = (Long) redisTemplate.opsForValue().get(idempotencyKey);

        if (existingTransactionId != null) {
            log.info("Found existing transaction for idempotency key: {}", existingTransactionId);
            TransactionEntity existing = transactionRepository.findById(existingTransactionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
            return buildPaymentResponse(existing, "Duplicate request - returning existing transaction");
        }

        // Check if transaction already exists for this trip with idempotency key
        TransactionEntity existingByKey = transactionRepository.findByIdempotencyKey(request.getIdempotencyKey())
                .orElse(null);

        if (existingByKey != null) {
            log.info("Found existing transaction by idempotency key in database: {}", existingByKey.getId());
            cacheIdempotencyKey(idempotencyKey, existingByKey.getId());
            return buildPaymentResponse(existingByKey, "Duplicate request - returning existing transaction");
        }

        // Determine payment method
        Long paymentMethodId = request.getPaymentMethodId();
        PaymentMethodEntity paymentMethod;

        if (paymentMethodId == null) {
            // Use default payment method
            paymentMethod = paymentMethodRepository.findByUserIdAndIsDefaultTrueAndIsActiveTrue(request.getRiderId())
                    .orElseThrow(() -> new BusinessException("No default payment method found"));
            paymentMethodId = paymentMethod.getId();
        } else {
            paymentMethod = paymentMethodRepository.findByIdAndUserId(paymentMethodId, request.getRiderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Payment method not found"));

            if (!paymentMethod.getIsActive()) {
                throw new BusinessException("Payment method is not active");
            }
        }

        // Create transaction entity
        TransactionEntity transaction = TransactionEntity.builder()
                .tripId(request.getTripId())
                .riderId(request.getRiderId())
                .driverId(request.getDriverId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(PaymentStatus.PROCESSING)
                .paymentMethodId(paymentMethodId)
                .paymentGateway(request.getPaymentGateway())
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        transaction = transactionRepository.save(transaction);
        log.info("Transaction created with status PROCESSING: id={}", transaction.getId());

        // Cache idempotency key immediately
        cacheIdempotencyKey(idempotencyKey, transaction.getId());

        // Process payment through gateway
        try {
            PaymentGateway gateway = getGateway(request.getPaymentGateway());
            GatewayResponse gatewayResponse = gateway.processPayment(
                    paymentMethod.getStripePaymentMethodId() != null ?
                            paymentMethod.getStripePaymentMethodId() : "MOCK-" + paymentMethodId,
                    request.getAmount(),
                    request.getCurrency(),
                    request.getIdempotencyKey()
            );

            if (gatewayResponse.isSuccess()) {
                transaction.setStatus(PaymentStatus.COMPLETED);
                transaction.setGatewayTransactionId(gatewayResponse.getTransactionId());
                transaction.setCompletedAt(LocalDateTime.now());
                log.info("Payment completed successfully: transactionId={}, gatewayTxnId={}",
                         transaction.getId(), gatewayResponse.getTransactionId());
            } else {
                transaction.setStatus(PaymentStatus.FAILED);
                transaction.setFailureReason(gatewayResponse.getErrorMessage());
                log.error("Payment failed: transactionId={}, reason={}",
                          transaction.getId(), gatewayResponse.getErrorMessage());
            }

        } catch (Exception e) {
            log.error("Payment processing exception", e);
            transaction.setStatus(PaymentStatus.FAILED);
            transaction.setFailureReason("Payment processing error: " + e.getMessage());
        }

        transaction = transactionRepository.save(transaction);

        // Publish payment event
        publishPaymentEvent(transaction);

        String message = transaction.getStatus() == PaymentStatus.COMPLETED ?
                "Payment processed successfully" : "Payment failed: " + transaction.getFailureReason();

        return buildPaymentResponse(transaction, message);
    }

    /**
     * Refund a payment
     */
    @Transactional
    public PaymentResponse refundPayment(RefundRequest request) {
        log.info("Processing refund for transaction: {}", request.getTransactionId());

        TransactionEntity transaction = transactionRepository.findById(request.getTransactionId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        if (transaction.getStatus() != PaymentStatus.COMPLETED) {
            throw new BusinessException("Can only refund completed transactions");
        }

        if (transaction.getStatus() == PaymentStatus.REFUNDED) {
            throw new BusinessException("Transaction already refunded");
        }

        BigDecimal refundAmount = request.getRefundAmount() != null ?
                request.getRefundAmount() : transaction.getAmount();

        if (refundAmount.compareTo(transaction.getAmount()) > 0) {
            throw new BusinessException("Refund amount cannot exceed original amount");
        }

        // Process refund through gateway
        try {
            PaymentGateway gateway = getGateway(transaction.getPaymentGateway());
            GatewayResponse gatewayResponse = gateway.refundPayment(
                    transaction.getGatewayTransactionId(),
                    refundAmount,
                    transaction.getCurrency()
            );

            if (gatewayResponse.isSuccess()) {
                boolean isFullRefund = refundAmount.compareTo(transaction.getAmount()) == 0;
                transaction.setStatus(isFullRefund ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
                transaction.setRefundAmount(refundAmount);
                transaction.setRefundedAt(LocalDateTime.now());
                transaction.setFailureReason(request.getReason());

                log.info("Refund completed successfully: transactionId={}, amount={}",
                         transaction.getId(), refundAmount);
            } else {
                throw new BusinessException("Refund failed: " + gatewayResponse.getErrorMessage());
            }

        } catch (Exception e) {
            log.error("Refund processing exception", e);
            throw new BusinessException("Refund processing error: " + e.getMessage());
        }

        transaction = transactionRepository.save(transaction);

        // Publish refund event
        publishPaymentEvent(transaction);

        return buildPaymentResponse(transaction, "Refund processed successfully");
    }

    /**
     * Get transaction history for a trip
     */
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByTripId(Long tripId) {
        log.info("Fetching transaction for trip: {}", tripId);
        return transactionRepository.findByTripId(tripId)
                .map(this::toTransactionDTO)
                .map(List::of)
                .orElse(List.of());
    }

    /**
     * Get transaction history for a user
     */
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByUserId(Long userId) {
        log.info("Fetching transactions for user: {}", userId);
        List<TransactionEntity> transactions = transactionRepository.findByRiderIdOrderByInitiatedAtDesc(userId);
        return transactions.stream()
                .map(this::toTransactionDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retry a failed payment
     */
    @Transactional
    public PaymentResponse retryFailedPayment(Long transactionId) {
        log.info("Retrying failed payment: transactionId={}", transactionId);

        TransactionEntity transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        if (transaction.getStatus() != PaymentStatus.FAILED) {
            throw new BusinessException("Can only retry failed transactions");
        }

        // Create new payment request from existing transaction
        ProcessPaymentRequest retryRequest = ProcessPaymentRequest.builder()
                .tripId(transaction.getTripId())
                .riderId(transaction.getRiderId())
                .driverId(transaction.getDriverId())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .paymentMethodId(transaction.getPaymentMethodId())
                .paymentGateway(transaction.getPaymentGateway())
                .idempotencyKey(transaction.getIdempotencyKey() + "-retry-" + System.currentTimeMillis())
                .build();

        return processPayment(retryRequest);
    }

    /**
     * Validate a payment method
     */
    public boolean validatePaymentMethod(Long paymentMethodId, Long userId) {
        log.info("Validating payment method: id={}, userId={}", paymentMethodId, userId);

        PaymentMethodEntity paymentMethod = paymentMethodRepository.findByIdAndUserId(paymentMethodId, userId)
                .orElse(null);

        if (paymentMethod == null || !paymentMethod.getIsActive()) {
            return false;
        }

        // Check expiry if card
        if (paymentMethod.getExpiryMonth() != null && paymentMethod.getExpiryYear() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (paymentMethod.getExpiryYear() < now.getYear() ||
                (paymentMethod.getExpiryYear() == now.getYear() &&
                 paymentMethod.getExpiryMonth() < now.getMonthValue())) {
                return false;
            }
        }

        return true;
    }

    // Helper methods

    private PaymentGateway getGateway(String gatewayName) {
        PaymentGateway gateway = paymentGateways.get(gatewayName.toLowerCase() + "Gateway");
        if (gateway == null) {
            throw new BusinessException("Unsupported payment gateway: " + gatewayName);
        }
        return gateway;
    }

    private void cacheIdempotencyKey(String key, Long transactionId) {
        redisTemplate.opsForValue().set(key, transactionId, IDEMPOTENCY_EXPIRY_MINUTES, TimeUnit.MINUTES);
    }

    private PaymentResponse buildPaymentResponse(TransactionEntity transaction, String message) {
        return PaymentResponse.builder()
                .transactionId(transaction.getId())
                .tripId(transaction.getTripId())
                .riderId(transaction.getRiderId())
                .driverId(transaction.getDriverId())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .status(transaction.getStatus())
                .paymentGateway(transaction.getPaymentGateway())
                .gatewayTransactionId(transaction.getGatewayTransactionId())
                .failureReason(transaction.getFailureReason())
                .initiatedAt(transaction.getInitiatedAt())
                .completedAt(transaction.getCompletedAt())
                .message(message)
                .build();
    }

    private TransactionDTO toTransactionDTO(TransactionEntity entity) {
        return TransactionDTO.builder()
                .id(entity.getId())
                .tripId(entity.getTripId())
                .riderId(entity.getRiderId())
                .driverId(entity.getDriverId())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .status(entity.getStatus())
                .paymentMethodId(entity.getPaymentMethodId())
                .paymentGateway(entity.getPaymentGateway())
                .gatewayTransactionId(entity.getGatewayTransactionId())
                .failureReason(entity.getFailureReason())
                .initiatedAt(entity.getInitiatedAt())
                .completedAt(entity.getCompletedAt())
                .refundedAt(entity.getRefundedAt())
                .refundAmount(entity.getRefundAmount())
                .build();
    }

    private void publishPaymentEvent(TransactionEntity transaction) {
        try {
            kafkaTemplate.send(PAYMENT_TOPIC, transaction.getTripId().toString(), transaction);
            log.info("Published payment event for transaction: {}", transaction.getId());
        } catch (Exception e) {
            log.error("Failed to publish payment event", e);
            // Don't fail the transaction if event publishing fails
        }
    }

    private void publishEvent(String eventType, Long userId, Long paymentMethodId) {
        try {
            Map<String, Object> event = Map.of(
                    "eventType", eventType,
                    "userId", userId,
                    "paymentMethodId", paymentMethodId,
                    "timestamp", LocalDateTime.now()
            );
            kafkaTemplate.send(PAYMENT_TOPIC, userId.toString(), event);
            log.info("Published event: {}", eventType);
        } catch (Exception e) {
            log.error("Failed to publish event", e);
        }
    }
}

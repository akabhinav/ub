package com.uber.payment.dto;

import com.uber.common.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long transactionId;
    private Long tripId;
    private Long riderId;
    private Long driverId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private String paymentGateway;
    private String gatewayTransactionId;
    private String failureReason;
    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
    private String message;
}

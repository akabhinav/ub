package com.uber.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessPaymentRequest {

    @NotNull(message = "Trip ID is required")
    private Long tripId;

    @NotNull(message = "Rider ID is required")
    private Long riderId;

    private Long driverId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @Size(min = 3, max = 3, message = "Currency must be 3 characters")
    @Builder.Default
    private String currency = "USD";

    private Long paymentMethodId; // If null, use default payment method

    @Size(max = 50, message = "Payment gateway must not exceed 50 characters")
    @Builder.Default
    private String paymentGateway = "STRIPE"; // STRIPE, PAYPAL, MOCK

    @NotNull(message = "Idempotency key is required")
    @Size(max = 255, message = "Idempotency key must not exceed 255 characters")
    private String idempotencyKey;
}

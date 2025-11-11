package com.uber.payment.dto;

import com.uber.common.enums.PaymentMethod;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddPaymentMethodRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Payment method type is required")
    private PaymentMethod methodType;

    @Size(min = 4, max = 4, message = "Card last 4 digits must be exactly 4 characters")
    private String cardLast4;

    @Size(max = 50, message = "Card brand must not exceed 50 characters")
    private String cardBrand;

    @Min(value = 1, message = "Expiry month must be between 1 and 12")
    @Max(value = 12, message = "Expiry month must be between 1 and 12")
    private Integer expiryMonth;

    @Min(value = 2024, message = "Expiry year must be in the future")
    private Integer expiryYear;

    private Boolean isDefault;

    @Size(max = 255, message = "Stripe payment method ID must not exceed 255 characters")
    private String stripePaymentMethodId;
}

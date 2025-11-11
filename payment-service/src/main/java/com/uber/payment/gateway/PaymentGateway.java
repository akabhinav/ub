package com.uber.payment.gateway;

import java.math.BigDecimal;

public interface PaymentGateway {

    /**
     * Process a payment through the gateway
     * @param paymentMethodId External payment method ID (e.g., Stripe payment method ID)
     * @param amount Amount to charge
     * @param currency Currency code
     * @param idempotencyKey Idempotency key for duplicate prevention
     * @return Gateway transaction ID
     */
    GatewayResponse processPayment(String paymentMethodId, BigDecimal amount, String currency, String idempotencyKey);

    /**
     * Refund a transaction
     * @param gatewayTransactionId Original transaction ID from gateway
     * @param amount Amount to refund
     * @param currency Currency code
     * @return Refund transaction ID
     */
    GatewayResponse refundPayment(String gatewayTransactionId, BigDecimal amount, String currency);

    /**
     * Validate a payment method
     * @param paymentMethodId Payment method ID to validate
     * @return true if valid
     */
    boolean validatePaymentMethod(String paymentMethodId);

    /**
     * Get gateway name
     * @return Gateway identifier
     */
    String getGatewayName();
}

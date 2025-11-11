package com.uber.payment.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Mock payment gateway for testing purposes
 * Always succeeds unless specific test conditions are met
 */
@Slf4j
@Component
public class MockGateway implements PaymentGateway {

    private static final String GATEWAY_NAME = "MOCK";

    @Override
    public GatewayResponse processPayment(String paymentMethodId, BigDecimal amount, String currency, String idempotencyKey) {
        log.info("Processing MOCK payment: paymentMethodId={}, amount={}, currency={}, idempotencyKey={}",
                 paymentMethodId, amount, currency, idempotencyKey);

        // Simulate failure for specific test cases
        if (paymentMethodId.contains("FAIL")) {
            log.warn("Mock payment failed (test scenario)");
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage("Mock payment failure for testing")
                    .errorCode("mock_test_failure")
                    .build();
        }

        String transactionId = "MOCK-" + UUID.randomUUID().toString();

        log.info("Mock payment successful: transactionId={}", transactionId);

        return GatewayResponse.builder()
                .success(true)
                .transactionId(transactionId)
                .build();
    }

    @Override
    public GatewayResponse refundPayment(String gatewayTransactionId, BigDecimal amount, String currency) {
        log.info("Processing MOCK refund: transactionId={}, amount={}, currency={}",
                 gatewayTransactionId, amount, currency);

        String refundId = "MOCK-REFUND-" + UUID.randomUUID().toString();

        log.info("Mock refund successful: refundId={}", refundId);

        return GatewayResponse.builder()
                .success(true)
                .transactionId(refundId)
                .build();
    }

    @Override
    public boolean validatePaymentMethod(String paymentMethodId) {
        log.info("Validating MOCK payment method: {}", paymentMethodId);
        // Always valid unless explicitly invalid
        return paymentMethodId != null && !paymentMethodId.contains("INVALID");
    }

    @Override
    public String getGatewayName() {
        return GATEWAY_NAME;
    }
}

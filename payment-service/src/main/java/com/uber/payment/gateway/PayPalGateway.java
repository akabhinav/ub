package com.uber.payment.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Simulated PayPal payment gateway integration
 * In production, this would use the PayPal SDK
 */
@Slf4j
@Component
public class PayPalGateway implements PaymentGateway {

    private static final String GATEWAY_NAME = "PAYPAL";

    @Override
    public GatewayResponse processPayment(String paymentMethodId, BigDecimal amount, String currency, String idempotencyKey) {
        log.info("Processing PayPal payment: paymentMethodId={}, amount={}, currency={}, idempotencyKey={}",
                 paymentMethodId, amount, currency, idempotencyKey);

        try {
            // Simulate PayPal API call
            // In production: Use PayPal SDK to create and execute payment

            // Simulate random failures (3% failure rate for testing)
            if (Math.random() < 0.03) {
                return GatewayResponse.builder()
                        .success(false)
                        .errorMessage("PayPal account not verified")
                        .errorCode("account_not_verified")
                        .build();
            }

            // Simulate processing delay
            Thread.sleep(150);

            String transactionId = "PAY-" + UUID.randomUUID().toString();

            log.info("PayPal payment successful: transactionId={}", transactionId);

            return GatewayResponse.builder()
                    .success(true)
                    .transactionId(transactionId)
                    .build();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("PayPal payment interrupted", e);
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage("Payment processing interrupted")
                    .errorCode("interrupted")
                    .build();
        } catch (Exception e) {
            log.error("PayPal payment failed", e);
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .errorCode("gateway_error")
                    .build();
        }
    }

    @Override
    public GatewayResponse refundPayment(String gatewayTransactionId, BigDecimal amount, String currency) {
        log.info("Processing PayPal refund: transactionId={}, amount={}, currency={}",
                 gatewayTransactionId, amount, currency);

        try {
            // Simulate PayPal refund API call
            // In production: Use PayPal SDK to process refund

            Thread.sleep(100);

            String refundId = "REFUND-" + UUID.randomUUID().toString();

            log.info("PayPal refund successful: refundId={}", refundId);

            return GatewayResponse.builder()
                    .success(true)
                    .transactionId(refundId)
                    .build();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("PayPal refund interrupted", e);
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage("Refund processing interrupted")
                    .errorCode("interrupted")
                    .build();
        } catch (Exception e) {
            log.error("PayPal refund failed", e);
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .errorCode("gateway_error")
                    .build();
        }
    }

    @Override
    public boolean validatePaymentMethod(String paymentMethodId) {
        log.info("Validating PayPal payment method: {}", paymentMethodId);
        // Simulate validation - in production would call PayPal API
        return paymentMethodId != null && paymentMethodId.contains("paypal");
    }

    @Override
    public String getGatewayName() {
        return GATEWAY_NAME;
    }
}

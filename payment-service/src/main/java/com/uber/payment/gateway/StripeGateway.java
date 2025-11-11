package com.uber.payment.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Simulated Stripe payment gateway integration
 * In production, this would use the Stripe SDK
 */
@Slf4j
@Component
public class StripeGateway implements PaymentGateway {

    private static final String GATEWAY_NAME = "STRIPE";

    @Override
    public GatewayResponse processPayment(String paymentMethodId, BigDecimal amount, String currency, String idempotencyKey) {
        log.info("Processing Stripe payment: paymentMethodId={}, amount={}, currency={}, idempotencyKey={}",
                 paymentMethodId, amount, currency, idempotencyKey);

        try {
            // Simulate Stripe API call
            // In production: Stripe.apiKey = stripeApiKey;
            // PaymentIntent intent = PaymentIntent.create(params);

            // Simulate random failures (5% failure rate for testing)
            if (Math.random() < 0.05) {
                return GatewayResponse.builder()
                        .success(false)
                        .errorMessage("Insufficient funds")
                        .errorCode("insufficient_funds")
                        .build();
            }

            // Simulate processing delay
            Thread.sleep(100);

            String transactionId = "ch_" + UUID.randomUUID().toString().replace("-", "");

            log.info("Stripe payment successful: transactionId={}", transactionId);

            return GatewayResponse.builder()
                    .success(true)
                    .transactionId(transactionId)
                    .build();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Stripe payment interrupted", e);
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage("Payment processing interrupted")
                    .errorCode("interrupted")
                    .build();
        } catch (Exception e) {
            log.error("Stripe payment failed", e);
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .errorCode("gateway_error")
                    .build();
        }
    }

    @Override
    public GatewayResponse refundPayment(String gatewayTransactionId, BigDecimal amount, String currency) {
        log.info("Processing Stripe refund: transactionId={}, amount={}, currency={}",
                 gatewayTransactionId, amount, currency);

        try {
            // Simulate Stripe refund API call
            // In production: Refund.create(params);

            Thread.sleep(50);

            String refundId = "re_" + UUID.randomUUID().toString().replace("-", "");

            log.info("Stripe refund successful: refundId={}", refundId);

            return GatewayResponse.builder()
                    .success(true)
                    .transactionId(refundId)
                    .build();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Stripe refund interrupted", e);
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage("Refund processing interrupted")
                    .errorCode("interrupted")
                    .build();
        } catch (Exception e) {
            log.error("Stripe refund failed", e);
            return GatewayResponse.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .errorCode("gateway_error")
                    .build();
        }
    }

    @Override
    public boolean validatePaymentMethod(String paymentMethodId) {
        log.info("Validating Stripe payment method: {}", paymentMethodId);
        // Simulate validation - in production would call Stripe API
        // In production: PaymentMethod.retrieve(paymentMethodId);
        return paymentMethodId != null && paymentMethodId.startsWith("pm_");
    }

    @Override
    public String getGatewayName() {
        return GATEWAY_NAME;
    }
}

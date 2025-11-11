package com.uber.payment.config;

import com.uber.payment.gateway.MockGateway;
import com.uber.payment.gateway.PayPalGateway;
import com.uber.payment.gateway.PaymentGateway;
import com.uber.payment.gateway.StripeGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class PaymentGatewayConfig {

    @Bean
    public Map<String, PaymentGateway> paymentGateways(
            StripeGateway stripeGateway,
            PayPalGateway payPalGateway,
            MockGateway mockGateway) {
        Map<String, PaymentGateway> gateways = new HashMap<>();
        gateways.put("stripeGateway", stripeGateway);
        gateways.put("paypalGateway", payPalGateway);
        gateways.put("mockGateway", mockGateway);
        return gateways;
    }
}

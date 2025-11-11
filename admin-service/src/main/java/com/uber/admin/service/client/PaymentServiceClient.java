package com.uber.admin.service.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceClient {

    private final WebClient paymentServiceClient;

    public BigDecimal getTotalRevenue() {
        return paymentServiceClient.get()
                .uri("/api/payments/revenue/total")
                .retrieve()
                .bodyToMono(BigDecimal.class)
                .block();
    }

    public BigDecimal getRevenueToday() {
        return paymentServiceClient.get()
                .uri("/api/payments/revenue/today")
                .retrieve()
                .bodyToMono(BigDecimal.class)
                .block();
    }

    public BigDecimal getRevenueThisMonth() {
        return paymentServiceClient.get()
                .uri("/api/payments/revenue/month")
                .retrieve()
                .bodyToMono(BigDecimal.class)
                .block();
    }

    public Map<String, BigDecimal> getRevenueByCity() {
        return paymentServiceClient.get()
                .uri("/api/payments/revenue/by-city")
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public Map<String, BigDecimal> getRevenueByPaymentMethod() {
        return paymentServiceClient.get()
                .uri("/api/payments/revenue/by-payment-method")
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public Map<String, Object> getRevenueStats(String startDate, String endDate, String city) {
        return paymentServiceClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/payments/revenue/stats")
                        .queryParam("startDate", startDate)
                        .queryParam("endDate", endDate)
                        .queryParam("city", city)
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}

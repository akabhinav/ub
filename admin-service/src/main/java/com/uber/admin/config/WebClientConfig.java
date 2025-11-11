package com.uber.admin.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient userServiceClient(WebClient.Builder builder) {
        return builder.baseUrl("http://user-service").build();
    }

    @Bean
    public WebClient driverServiceClient(WebClient.Builder builder) {
        return builder.baseUrl("http://driver-service").build();
    }

    @Bean
    public WebClient tripServiceClient(WebClient.Builder builder) {
        return builder.baseUrl("http://trip-service").build();
    }

    @Bean
    public WebClient paymentServiceClient(WebClient.Builder builder) {
        return builder.baseUrl("http://payment-service").build();
    }

    @Bean
    public WebClient ratingServiceClient(WebClient.Builder builder) {
        return builder.baseUrl("http://rating-service").build();
    }
}

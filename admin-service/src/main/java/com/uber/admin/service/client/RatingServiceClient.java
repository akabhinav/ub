package com.uber.admin.service.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RatingServiceClient {

    private final WebClient ratingServiceClient;

    public Double getAverageRating() {
        return ratingServiceClient.get()
                .uri("/api/ratings/average")
                .retrieve()
                .bodyToMono(Double.class)
                .block();
    }

    public Long getTotalRatingsCount() {
        return ratingServiceClient.get()
                .uri("/api/ratings/count")
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    public Map<String, Object> getRatingStats() {
        return ratingServiceClient.get()
                .uri("/api/ratings/stats")
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public Double getDriverAverageRating(Long driverId) {
        return ratingServiceClient.get()
                .uri("/api/ratings/driver/{driverId}/average", driverId)
                .retrieve()
                .bodyToMono(Double.class)
                .block();
    }

    public Double getUserAverageRating(Long userId) {
        return ratingServiceClient.get()
                .uri("/api/ratings/user/{userId}/average", userId)
                .retrieve()
                .bodyToMono(Double.class)
                .block();
    }
}

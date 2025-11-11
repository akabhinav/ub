package com.uber.admin.service.client;

import com.uber.admin.dto.TripAnalytics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripServiceClient {

    private final WebClient tripServiceClient;

    public List<TripAnalytics> getAllTrips() {
        return tripServiceClient.get()
                .uri("/api/trips")
                .retrieve()
                .bodyToFlux(TripAnalytics.class)
                .collectList()
                .block();
    }

    public TripAnalytics getTripById(Long tripId) {
        return tripServiceClient.get()
                .uri("/api/trips/{id}", tripId)
                .retrieve()
                .bodyToMono(TripAnalytics.class)
                .block();
    }

    public Long getTotalTripsCount() {
        return tripServiceClient.get()
                .uri("/api/trips/count")
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    public Long getActiveTripsCount() {
        return tripServiceClient.get()
                .uri("/api/trips/count/active")
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    public Map<String, Long> getTripsByStatus() {
        return tripServiceClient.get()
                .uri("/api/trips/stats/by-status")
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public List<Map<String, Object>> getPopularRoutes(String city, Integer limit) {
        return tripServiceClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/trips/analytics/popular-routes")
                        .queryParam("city", city)
                        .queryParam("limit", limit)
                        .build())
                .retrieve()
                .bodyToFlux(Map.class)
                .collectList()
                .block();
    }

    public Map<String, Object> getPeakHours(String city, String date) {
        return tripServiceClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/trips/analytics/peak-hours")
                        .queryParam("city", city)
                        .queryParam("date", date)
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public List<TripAnalytics> getDisputedTrips() {
        return tripServiceClient.get()
                .uri("/api/trips/disputes")
                .retrieve()
                .bodyToFlux(TripAnalytics.class)
                .collectList()
                .block();
    }

    public void resolveDispute(Long tripId, String resolution, String resolvedBy) {
        tripServiceClient.put()
                .uri("/api/trips/{id}/dispute/resolve", tripId)
                .bodyValue(Map.of("resolution", resolution, "resolvedBy", resolvedBy))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
}

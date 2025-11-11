package com.uber.admin.service.client;

import com.uber.admin.dto.DriverPerformanceDTO;
import com.uber.admin.dto.DriverVerificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DriverServiceClient {

    private final WebClient driverServiceClient;

    public List<DriverVerificationDTO> getPendingVerifications() {
        return driverServiceClient.get()
                .uri("/api/drivers/verification/pending")
                .retrieve()
                .bodyToFlux(DriverVerificationDTO.class)
                .collectList()
                .block();
    }

    public List<DriverPerformanceDTO> getAllDrivers() {
        return driverServiceClient.get()
                .uri("/api/drivers")
                .retrieve()
                .bodyToFlux(DriverPerformanceDTO.class)
                .collectList()
                .block();
    }

    public DriverVerificationDTO getDriverById(Long driverId) {
        return driverServiceClient.get()
                .uri("/api/drivers/{id}", driverId)
                .retrieve()
                .bodyToMono(DriverVerificationDTO.class)
                .block();
    }

    public void approveDriver(Long driverId, String approvedBy) {
        driverServiceClient.put()
                .uri("/api/drivers/{id}/verify", driverId)
                .bodyValue(Map.of("status", "APPROVED", "approvedBy", approvedBy))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void rejectDriver(Long driverId, String reason, String rejectedBy) {
        driverServiceClient.put()
                .uri("/api/drivers/{id}/verify", driverId)
                .bodyValue(Map.of("status", "REJECTED", "reason", reason, "rejectedBy", rejectedBy))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public Long getTotalDriversCount() {
        return driverServiceClient.get()
                .uri("/api/drivers/count")
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    public Long getActiveDriversCount() {
        return driverServiceClient.get()
                .uri("/api/drivers/count/active")
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    public Map<String, Long> getDriversByCity() {
        return driverServiceClient.get()
                .uri("/api/drivers/stats/by-city")
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public List<DriverPerformanceDTO> getDriverPerformance(String city, String period) {
        return driverServiceClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/drivers/performance")
                        .queryParam("city", city)
                        .queryParam("period", period)
                        .build())
                .retrieve()
                .bodyToFlux(DriverPerformanceDTO.class)
                .collectList()
                .block();
    }
}

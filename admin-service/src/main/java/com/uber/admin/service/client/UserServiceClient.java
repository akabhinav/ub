package com.uber.admin.service.client;

import com.uber.admin.dto.UserManagementDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceClient {

    private final WebClient userServiceClient;

    public List<UserManagementDTO> getAllUsers() {
        return userServiceClient.get()
                .uri("/api/users")
                .retrieve()
                .bodyToFlux(UserManagementDTO.class)
                .collectList()
                .block();
    }

    public UserManagementDTO getUserById(Long userId) {
        return userServiceClient.get()
                .uri("/api/users/{id}", userId)
                .retrieve()
                .bodyToMono(UserManagementDTO.class)
                .block();
    }

    public Map<String, Object> getUserStats(Long userId) {
        return userServiceClient.get()
                .uri("/api/users/{id}/stats", userId)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public void suspendUser(Long userId, String reason) {
        userServiceClient.put()
                .uri("/api/users/{id}/suspend", userId)
                .bodyValue(Map.of("reason", reason))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void activateUser(Long userId) {
        userServiceClient.put()
                .uri("/api/users/{id}/activate", userId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public Long getTotalUsersCount() {
        return userServiceClient.get()
                .uri("/api/users/count")
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    public Long getActiveUsersCount() {
        return userServiceClient.get()
                .uri("/api/users/count/active")
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    public Map<String, Long> getUsersByCity() {
        return userServiceClient.get()
                .uri("/api/users/stats/by-city")
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}

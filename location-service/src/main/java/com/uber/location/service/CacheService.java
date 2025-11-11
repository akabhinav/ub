package com.uber.location.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.uber.location.model.LocationUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CacheService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private static final String LOCATION_CACHE_PREFIX = "location:user:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(5); // Cache for 5 minutes

    /**
     * Cache user location in Redis
     */
    public void cacheUserLocation(String userId, LocationUpdate locationUpdate) {
        try {
            String key = LOCATION_CACHE_PREFIX + userId;
            String value = objectMapper.writeValueAsString(locationUpdate);
            redisTemplate.opsForValue().set(key, value, CACHE_TTL);
            log.debug("Cached location for user: {}", userId);
        } catch (JsonProcessingException e) {
            log.error("Error caching location for user: {}", userId, e);
        }
    }

    /**
     * Get cached user location from Redis
     */
    public Optional<LocationUpdate> getUserLocation(String userId) {
        try {
            String key = LOCATION_CACHE_PREFIX + userId;
            String value = redisTemplate.opsForValue().get(key);

            if (value != null) {
                LocationUpdate location = objectMapper.readValue(value, LocationUpdate.class);
                log.debug("Retrieved cached location for user: {}", userId);
                return Optional.of(location);
            }
        } catch (JsonProcessingException e) {
            log.error("Error retrieving cached location for user: {}", userId, e);
        }
        return Optional.empty();
    }

    /**
     * Invalidate cached location for a user
     */
    public void invalidateUserLocation(String userId) {
        String key = LOCATION_CACHE_PREFIX + userId;
        redisTemplate.delete(key);
        log.debug("Invalidated cached location for user: {}", userId);
    }
}

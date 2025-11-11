package com.uber.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class RateLimitingFilter extends AbstractGatewayFilterFactory<RateLimitingFilter.Config> {

    private final ReactiveRedisTemplate<String, String> redisTemplate;

    public RateLimitingFilter(ReactiveRedisTemplate<String, String> redisTemplate) {
        super(Config.class);
        this.redisTemplate = redisTemplate;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            String key = "rate_limit:" + (userId != null ? userId : exchange.getRequest().getRemoteAddress());

            return redisTemplate.opsForValue()
                    .increment(key)
                    .flatMap(count -> {
                        if (count == 1) {
                            // Set expiry on first request
                            return redisTemplate.expire(key, Duration.ofSeconds(config.getTimeWindowSeconds()))
                                    .flatMap(success -> processRequest(count, config, exchange, chain));
                        } else {
                            return processRequest(count, config, exchange, chain);
                        }
                    });
        };
    }

    private Mono<Void> processRequest(Long count, Config config,
            org.springframework.web.server.ServerWebExchange exchange,
            org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        if (count > config.getMaxRequests()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Rate limit exceeded. Max " + config.getMaxRequests() + " requests per " +
                    config.getTimeWindowSeconds() + " seconds");
        }

        exchange.getResponse().getHeaders().add("X-RateLimit-Limit", String.valueOf(config.getMaxRequests()));
        exchange.getResponse().getHeaders().add("X-RateLimit-Remaining",
                String.valueOf(config.getMaxRequests() - count));

        return chain.filter(exchange);
    }

    public static class Config {
        private int maxRequests = 100;
        private int timeWindowSeconds = 60;

        public int getMaxRequests() {
            return maxRequests;
        }

        public void setMaxRequests(int maxRequests) {
            this.maxRequests = maxRequests;
        }

        public int getTimeWindowSeconds() {
            return timeWindowSeconds;
        }

        public void setTimeWindowSeconds(int timeWindowSeconds) {
            this.timeWindowSeconds = timeWindowSeconds;
        }
    }
}

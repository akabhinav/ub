package com.uber.pricing.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@ConfigurationProperties(prefix = "pricing")
@Data
public class PricingProperties {

    private Surge surge = new Surge();
    private Fare fare = new Fare();
    private Cache cache = new Cache();

    @Data
    public static class Surge {
        private long calculationInterval = 60000; // 1 minute
        private int expirationMinutes = 5;
        private BigDecimal maxMultiplier = BigDecimal.valueOf(5.0);
        private int minDriversThreshold = 3;
    }

    @Data
    public static class Fare {
        private String defaultCurrency = "USD";
        private int estimateValidityMinutes = 5;
        private int roundingScale = 2;
    }

    @Data
    public static class Cache {
        private long pricingRulesTtl = 3600; // 1 hour
        private long surgeTtl = 300; // 5 minutes
    }
}

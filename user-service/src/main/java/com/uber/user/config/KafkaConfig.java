package com.uber.user.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka Configuration
 * Configures Kafka topics and messaging infrastructure.
 *
 * Topics:
 * - user-created: Published when a new user is created
 * - user-updated: Published when a user profile is updated
 * - user-deleted: Published when a user is deleted
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
@Configuration
public class KafkaConfig {

    /**
     * Topic for user creation events
     */
    @Bean
    public NewTopic userCreatedTopic() {
        return TopicBuilder.name("user-created")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("compression.type", "snappy")
                .build();
    }

    /**
     * Topic for user update events
     */
    @Bean
    public NewTopic userUpdatedTopic() {
        return TopicBuilder.name("user-updated")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("compression.type", "snappy")
                .build();
    }

    /**
     * Topic for user deletion events
     */
    @Bean
    public NewTopic userDeletedTopic() {
        return TopicBuilder.name("user-deleted")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("compression.type", "snappy")
                .build();
    }

    /**
     * Topic for user rating updates
     */
    @Bean
    public NewTopic userRatingUpdatedTopic() {
        return TopicBuilder.name("user-rating-updated")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("compression.type", "snappy")
                .build();
    }
}

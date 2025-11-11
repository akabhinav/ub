package com.uber.admin.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.uber.admin.repository.elasticsearch")
public class ElasticsearchConfig {
    // Elasticsearch configuration is handled by Spring Boot auto-configuration
    // Additional custom configuration can be added here if needed
}

package com.schmidt.benedikt.payroll_accounting.config.application.integrations;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration specifically for accessing the fake external time recordings platform from client "google"
 */
@ConfigurationProperties(prefix = "google.timerecordings")
public record GoogleTimeRecordingsProperties(
        String baseUrl,
        String endpoint,
        String apiKey
) {
}

package com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings;

import com.schmidt.benedikt.payroll_accounting.config.application.integrations.GoogleTimeRecordingsProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Service class to access the fake external time recordings service for client "google"
 * while running internally for ease of use, this should in a normal landscape access an external service
 * that is hosted on a different host.
 * All currently necessary configuration is done in the properties file
 */
@Service
public class GoogleTimeRecordingsFetchService {

    private final WebClient webClient;
    private final GoogleTimeRecordingsProperties properties;

    public GoogleTimeRecordingsFetchService(GoogleTimeRecordingsProperties properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.baseUrl())
                .build();
    }

    /**
     * @param since
     * @return all time recording entries since given time
     */
    public List<GoogleTimeRecordingEntryDto> fetchTimeEntriesSince(LocalDateTime since) {
        return webClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.endpoint())
                        .queryParam("since", since)
                        .build()
                )
                .headers(httpHeaders -> httpHeaders.put("X-API-KEY", Collections.singletonList(properties.apiKey())))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<GoogleTimeRecordingEntryDto>>() {
                })
                .block();
    }

}

package com.schmidt.benedikt.payroll_accounting.service.external;

import com.schmidt.benedikt.payroll_accounting.config.external.GoogleTimeRecordingsProperties;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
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
public class GoogleTimeRecordingsService {


    private final WebClient webClient;
    private final GoogleTimeRecordingsProperties properties;

    public GoogleTimeRecordingsService(GoogleTimeRecordingsProperties properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.baseUrl())
                .build();
    }

    /**
     * @param since
     * @return all time recording entries since given time
     */
    public List<GoogleRecordingEntryDto> fetchTimeEntriesSince(LocalDateTime since) {
        return webClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.endpoint())
                        .queryParam("since", since)
                        .build()
                )
                .headers(httpHeaders -> httpHeaders.put("X-API-KEY", Collections.singletonList(properties.apiKey())))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<GoogleRecordingEntryDto>>() {
                })
                .block();
    }

}

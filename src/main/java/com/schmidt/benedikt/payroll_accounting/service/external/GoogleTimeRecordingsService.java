package com.schmidt.benedikt.payroll_accounting.service.external;

import com.schmidt.benedikt.payroll_accounting.config.external.GoogleTimeRecordingsProperties;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GoogleTimeRecordingsService {


    private final WebClient webClient;
    private final GoogleTimeRecordingsProperties properties;

    public GoogleTimeRecordingsService(GoogleTimeRecordingsProperties properties) {
        this.properties = properties;

        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())   // sets https://api.google.com/time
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
                        .path(properties.getEndpoint())
                        .queryParam("since", since)
                        .build()
                )
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<GoogleRecordingEntryDto>>() {
                })
                .block();
    }

}

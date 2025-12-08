package com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings;

import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.dto.GoogleTimeRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.scheduler.exception.GoogleImportApiClientException;
import com.schmidt.benedikt.payroll_accounting.scheduler.exception.GoogleImportApiException;
import com.schmidt.benedikt.payroll_accounting.scheduler.exception.GoogleImportApiServerException;
import com.schmidt.benedikt.payroll_accounting.scheduler.exception.GoogleImportValidationException;
import com.schmidt.benedikt.payroll_accounting.config.application.integrations.GoogleTimeRecordingsProperties;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class to access the fake external time recordings service for client "google"
 * while running internally for ease of use, this should in a normal landscape access an external service
 * that is hosted on a different host.
 * All currently necessary configuration is done in the properties file
 */
@Service
public class GoogleTimeRecordingsClient {

    private final WebClient webClient;
    private final GoogleTimeRecordingsProperties properties;
    private final Validator validator;

    public GoogleTimeRecordingsClient(GoogleTimeRecordingsProperties properties, Validator validator) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.baseUrl())
                .build();
        this.validator = validator;
    }

    /**
     * calls the external google time recordings server to get newly created time recording entries since given time.
     * Values will be validated before return
     *
     * @param since
     * @return all time recording entries since given time
     */
    public List<GoogleTimeRecordingEntryDto> fetchTimeEntriesSince(LocalDateTime since) {
        try {
            List<GoogleTimeRecordingEntryDto> timeRecordingEntries = webClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path(properties.endpoint())
                            .queryParam("since", since)
                            .build()
                    )
                    .headers(httpHeaders -> httpHeaders.put("X-API-KEY", Collections.singletonList(properties.apiKey())))
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            response.bodyToMono(String.class)
                                    .map(body -> new GoogleImportApiClientException(
                                            "Client error " + response.statusCode() + ": " + body, null))
                    )
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            response.bodyToMono(String.class)
                                    .map(body -> new GoogleImportApiServerException(
                                            "Server error " + response.statusCode() + ": " + body, null))
                    )
                    .bodyToMono(new ParameterizedTypeReference<List<GoogleTimeRecordingEntryDto>>() {
                    })
                    .block();

            if (timeRecordingEntries == null || timeRecordingEntries.isEmpty()) {
                return Collections.emptyList();
            }

            validate(timeRecordingEntries);

            return timeRecordingEntries;
        } catch (GoogleImportValidationException e) {
            throw e;
        } catch (WebClientResponseException e) {
            // covers 4xx/5xx that weren't caught above
            throw new GoogleImportApiException("HTTP error from Google API: " + e.getStatusCode() + " - " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            throw new GoogleImportApiException("Unexpected Google API error: " + e.getMessage(), e);
        }
    }

    /**
     * Bean validation of all entries; throws {@link GoogleImportValidationException} if something went wrong
     * @param timeRecordingEntries
     */
    private void validate(List<GoogleTimeRecordingEntryDto> timeRecordingEntries) {
        Set<ConstraintViolation<GoogleTimeRecordingEntryDto>> violations = timeRecordingEntries.stream()
                .flatMap(entry -> validator.validate(entry).stream())
                .collect(Collectors.toSet());

        if (!violations.isEmpty()) {
            List<String> messages = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .toList();

            throw new GoogleImportValidationException("Google API returned invalid data", messages);
        }
    }

}

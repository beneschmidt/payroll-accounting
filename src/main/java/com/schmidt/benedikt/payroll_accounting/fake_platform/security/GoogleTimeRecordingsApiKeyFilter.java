package com.schmidt.benedikt.payroll_accounting.fake_platform.security;

import com.schmidt.benedikt.payroll_accounting.config.application.integrations.GoogleTimeRecordingsProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * this is a filter for the external time recordings platform that runs internally for this approach. It will be called
 * even on the APIs exposed from the real application, but will not be furthered looked at because the filter will check
 * for the fake API url to decide if an API is required here.
 * In a real world scenario, these would not mix, it's just here to fake a somewhat secured external platform
 * that requires API keys to work.
 * The specific controllers which need an api key are specifically listed in the
 * {@link com.schmidt.benedikt.payroll_accounting.security.SecurityConfig} to excluded user authentication.
 */
@Component
public class GoogleTimeRecordingsApiKeyFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-KEY";
    public static final String GOOGLE_EXTERNAL_API = "/externalapi/google/";

    private final GoogleTimeRecordingsProperties properties;
    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleTimeRecordingsApiKeyFilter.class);

    public GoogleTimeRecordingsApiKeyFilter(GoogleTimeRecordingsProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // only used for the fake time recordings platform that in this example runs in the same app
        // api keys will at this time therefore only be checked if the requested API matches the
        // fake API url
        if (request.getRequestURI().startsWith(GOOGLE_EXTERNAL_API)) {

            LOGGER.debug("checking API key for call");

            String apiKey = request.getHeader(API_KEY_HEADER);
            if (apiKey == null || !apiKey.equals(properties.apiKey())) {
                LOGGER.debug("Invalid API key");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid API key");
                return;
            }
            LOGGER.debug("API Key valid");

            // INFO: if an API key was used for the internal app for non user authenticated requests
            // it would also be possible to store a UsernamePasswordAuthenticationToken here with a principal
            // that could be used to identify the calling client in services through a specific service class
        }

        filterChain.doFilter(request, response);
    }
}

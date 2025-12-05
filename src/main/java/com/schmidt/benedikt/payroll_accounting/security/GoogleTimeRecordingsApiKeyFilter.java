package com.schmidt.benedikt.payroll_accounting.security;

import com.schmidt.benedikt.payroll_accounting.config.external.GoogleTimeRecordingsProperties;
import com.schmidt.benedikt.payroll_accounting.utils.Plogger;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class GoogleTimeRecordingsApiKeyFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-KEY";
    public static final String GOOGLE_EXTERNAL_API = "/externalapi/google/";

    private final GoogleTimeRecordingsProperties properties;
    private static final Plogger log = Plogger.get();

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
        if (request.getRequestURI().startsWith(GOOGLE_EXTERNAL_API)) {

            log.debug("checking API key for call");

            String apiKey = request.getHeader(API_KEY_HEADER);
            if (apiKey == null || !apiKey.equals(properties.apiKey())) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid API key");
                return;
            }
            log.debug("API Key looking good");
        }

        log.info("request went through: {}", request.getRequestURI());
        log.info("auth: {}", request.getHeader("Authorization"));

        filterChain.doFilter(request, response);
    }
}

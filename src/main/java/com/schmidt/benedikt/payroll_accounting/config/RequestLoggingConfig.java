package com.schmidt.benedikt.payroll_accounting.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.CommonsRequestLoggingFilter;

@Component
public class RequestLoggingConfig {

    @Bean
    public CommonsRequestLoggingFilter requestLoggingFilter(
            @Value("${logging.request.include-payload:true}") boolean includePayload,
            @Value("${logging.request.max-payload-length:64000}") int maxPayloadLength
    ) {
        CommonsRequestLoggingFilter loggingFilter = new CommonsRequestLoggingFilter();
        loggingFilter.setIncludeClientInfo(true);
        loggingFilter.setIncludeQueryString(true);
        loggingFilter.setIncludePayload(includePayload);
        loggingFilter.setMaxPayloadLength(maxPayloadLength);
        return loggingFilter;
    }
}

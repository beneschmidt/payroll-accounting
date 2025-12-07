package com.schmidt.benedikt.payroll_accounting.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;


/**
 * EntryPoint wraps AuthenticationExceptions that result in a generic FORBIDDEN response with no message
 * into an UNAUTHORIZED response with a spring message.
 * <p>
 * This is currently only used by failures in the JWTFilterChain or when
 * Spring does not flag a request as 'authenticated' even though authentication is required, e.g. no authentication was
 * provided at all
 */
@Component
public class PayrollAccountingAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(authException.getMessage());
    }
}

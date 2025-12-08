package com.schmidt.benedikt.payroll_accounting.security;

import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import com.schmidt.benedikt.payroll_accounting.domain.usr.UsrService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * current api is secured through JWT tokens based on client and usrname. The usr needs to exist in the database.
 *
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final List<String> SWAGGER_WHITELIST = List.of(
            "/swagger-ui",
            "/swagger-ui.html",
            "/v3/api-docs"
    );

    private final JwtService jwtService;
    private final UsrService usrService;

    public JwtAuthenticationFilter(JwtService jwtService, UsrService usrService) {
        this.jwtService = jwtService;
        this.usrService = usrService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        // if the header is not included or wrongly formatted, an authorization is not possible, spring will do the rest
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // if any JWT token check from here on redeems the token as unusable
        // (expired, invalid signature, malformed, etc.) an exception will be thrown and spring will do the rest


        String token = header.substring(7);
        String usrname = jwtService.extractUsrname(token);
        String client = jwtService.extractClaim(token, "client");

        if (usrname != null && client != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // usr needs to exist in the database, otherwise no authentication will be provided, spring will do the rest
            Usr usr = usrService.findByClientAndUsrname(client, usrname).orElse(null);

            if (usr != null && jwtService.isTokenValid(token, usr)) {
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(usr, null, List.of());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } else {
                LOGGER.warn("User tried to access with a token signed by a usrname not existing in the database!");
            }
        }

        filterChain.doFilter(request, response);
    }
    private boolean isSwagger(HttpServletRequest request) {
        String path = request.getRequestURI();
        return SWAGGER_WHITELIST.stream().anyMatch(path::startsWith);
    }
}

package com.schmidt.benedikt.payroll_accounting.security;

import com.schmidt.benedikt.payroll_accounting.config.filter.JwtAuthenticationFilter;
import com.schmidt.benedikt.payroll_accounting.fake_platform.security.GoogleTimeRecordingsApiKeyFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final GoogleTimeRecordingsApiKeyFilter apiKeyFilter;
    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(GoogleTimeRecordingsApiKeyFilter apiKeyFilter, JwtAuthenticationFilter jwtAuthFilter) {
        this.apiKeyFilter = apiKeyFilter;
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // disable CSRF for APIs
                .cors(cors -> {})
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // for the internally running fake external api, authorization runs through an ApiKeyFilter
                        // this is just for the fake platform to not require user authentication
                        .requestMatchers("/externalapi/**").permitAll()
                        // open endpoints (login, register, token refresh...)
                        .requestMatchers("/api/auth/**").permitAll()
                        // all currently internal calls should be authenticated
                        .anyRequest().authenticated()   // allow all endpoints
                )
                .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}


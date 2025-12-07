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
    private final PayrollAccountingAuthenticationEntryPoint payrollAccountingAuthenticationEntryPoint;

    public SecurityConfig(GoogleTimeRecordingsApiKeyFilter apiKeyFilter, JwtAuthenticationFilter jwtAuthFilter, PayrollAccountingAuthenticationEntryPoint payrollAccountingAuthenticationEntryPoint) {
        this.apiKeyFilter = apiKeyFilter;
        this.jwtAuthFilter = jwtAuthFilter;
        this.payrollAccountingAuthenticationEntryPoint = payrollAccountingAuthenticationEntryPoint;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // disable CSRF for APIs
                .csrf(AbstractHttpConfigurer::disable)
                // cors will be handled by CorsFilter
                .cors(cors -> {
                })
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // for the internally running fake external api, authorization runs through an ApiKeyFilter
                        // this is just for the fake platform to not require user authentication
                        .requestMatchers("/externalapi/**").permitAll()
                        // all currently internal calls should be authenticated
                        .requestMatchers("/api/auth/**").permitAll()
                        // authenticate all other endpoints
                        .anyRequest().authenticated()
                )
                .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(payrollAccountingAuthenticationEntryPoint));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}


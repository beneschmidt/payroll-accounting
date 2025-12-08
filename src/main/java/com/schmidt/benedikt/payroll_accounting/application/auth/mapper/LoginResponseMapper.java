package com.schmidt.benedikt.payroll_accounting.application.auth.mapper;

import com.schmidt.benedikt.payroll_accounting.application.auth.dto.LoginResponseDto;
import com.schmidt.benedikt.payroll_accounting.security.JwtToken;
import org.springframework.stereotype.Service;

@Service
public class LoginResponseMapper {
    public LoginResponseDto toDto(JwtToken jwtToken) {
        return new LoginResponseDto(jwtToken.accessToken(), jwtToken.expiresIn(), jwtToken.tokenType());
    }
}

package com.schmidt.benedikt.payroll_accounting.application.auth;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto request) {
        return authenticationService.login(request);
    }

    @PostMapping("/register")
    public String register(@Valid @RequestBody LoginRequestDto request) {
        return authenticationService.register(request.client(), request.usrname(), request.password()).getUsrname();
    }
}

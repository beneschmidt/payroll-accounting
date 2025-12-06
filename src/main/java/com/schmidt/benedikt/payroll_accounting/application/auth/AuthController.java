package com.schmidt.benedikt.payroll_accounting.application.auth;

import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        return authenticationService.login(request.client(), request.usrname(), request.password());
    }

    @PostMapping("/register")
    public Usr register(@RequestBody LoginRequest request) {
        return authenticationService.register(request.client(), request.usrname(), request.password());
    }
}

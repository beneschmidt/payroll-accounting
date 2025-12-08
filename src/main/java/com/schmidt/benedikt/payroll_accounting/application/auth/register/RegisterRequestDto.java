package com.schmidt.benedikt.payroll_accounting.application.auth.register;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequestDto(@NotBlank
                                 String client,
                                 @NotBlank
                                 String usrname,
                                 @NotBlank
                                 String password) {
}

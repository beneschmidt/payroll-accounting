package com.schmidt.benedikt.payroll_accounting.security;

import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserService {
    public Usr getAuthenticatedUsr() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Usr) auth.getPrincipal(); // the full user from JWT filter
    }
}

package com.schmidt.benedikt.payroll_accounting.application.auth;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import com.schmidt.benedikt.payroll_accounting.domain.usr.UsrRepository;
import com.schmidt.benedikt.payroll_accounting.domain.usr.UsrService;
import com.schmidt.benedikt.payroll_accounting.security.JwtService;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final EntityManager entityManager;
    private final UsrRepository usrRepository;
    private final UsrService usrService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(EntityManager entityManager, UsrRepository usrRepository, UsrService usrService,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService) {
        this.entityManager = entityManager;
        this.usrRepository = usrRepository;
        this.usrService = usrService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String login(String client, String usrname, String rawPassword) {
        Usr user = usrService.getUsr(client, usrname)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtService.generateToken(user);
        LOGGER.info("user {} logged in", usrname);
        return token;
    }


    // used only
    public Usr register(String client, String usrname, String password) {
        Usr usr = new Usr();
        Client clientRef = entityManager.getReference(Client.class, client);
        usr.setClient(clientRef);
        usr.setUsrname(usrname);
        String hash = passwordEncoder.encode(password);
        usr.setPassword(hash);

        // TODO not sure if here or usrservice

        return usrRepository.save(usr);
    }
}

package com.schmidt.benedikt.payroll_accounting.application.auth;

import com.schmidt.benedikt.payroll_accounting.application.auth.exception.InvalidCredentialsException;
import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import com.schmidt.benedikt.payroll_accounting.domain.usr.UsrRepository;
import com.schmidt.benedikt.payroll_accounting.domain.usr.UsrService;
import com.schmidt.benedikt.payroll_accounting.security.JwtService;
import com.schmidt.benedikt.payroll_accounting.security.JwtToken;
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
    private final LoginResponseMapper loginResponseMapper;
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(EntityManager entityManager, UsrRepository usrRepository, UsrService usrService,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService, LoginResponseMapper loginResponseMapper) {
        this.entityManager = entityManager;
        this.usrRepository = usrRepository;
        this.usrService = usrService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginResponseMapper = loginResponseMapper;
    }

    public LoginResponseDto login(LoginRequestDto request) {
        Usr user = usrService.getUsr(request.client(), request.usrname())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        JwtToken token = jwtService.generateToken(user);
        LOGGER.info("successfully logged in usr {}", request.usrname());
        return loginResponseMapper.toDto(token);
    }


    // used only
    public Usr register(String client, String usrname, String password) {
        Usr usr = new Usr();
        Client clientRef = entityManager.getReference(Client.class, client);
        usr.setClient(clientRef);
        usr.setUsrname(usrname);
        String hash = passwordEncoder.encode(password);
        usr.setPassword(hash);

        return usrRepository.save(usr);
    }
}

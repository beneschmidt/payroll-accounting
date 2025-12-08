package com.schmidt.benedikt.payroll_accounting.application.auth;

import com.schmidt.benedikt.payroll_accounting.application.auth.exception.InvalidCredentialsException;
import com.schmidt.benedikt.payroll_accounting.application.auth.exception.UsrAlreadyExistingException;
import com.schmidt.benedikt.payroll_accounting.application.auth.login.LoginRequestDto;
import com.schmidt.benedikt.payroll_accounting.application.auth.login.LoginResponseDto;
import com.schmidt.benedikt.payroll_accounting.application.auth.login.LoginResponseMapper;
import com.schmidt.benedikt.payroll_accounting.application.auth.register.RegisterReponseMapper;
import com.schmidt.benedikt.payroll_accounting.application.auth.register.RegisterResponseDto;
import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.client.ClientService;
import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import com.schmidt.benedikt.payroll_accounting.domain.usr.UsrService;
import com.schmidt.benedikt.payroll_accounting.security.JwtService;
import com.schmidt.benedikt.payroll_accounting.security.JwtToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthenticationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationService.class);

    private final UsrService usrService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginResponseMapper loginResponseMapper;
    private final RegisterReponseMapper registerReponseMapper;
    private final ClientService clientService;

    public AuthenticationService(UsrService usrService,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService, LoginResponseMapper loginResponseMapper, RegisterReponseMapper registerReponseMapper, ClientService clientService) {
        this.usrService = usrService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginResponseMapper = loginResponseMapper;
        this.registerReponseMapper = registerReponseMapper;
        this.clientService = clientService;
    }

    public LoginResponseDto login(LoginRequestDto request) {
        Usr user = usrService.findByClientAndUsrname(request.client(), request.usrname())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        JwtToken token = jwtService.generateToken(user);
        LOGGER.info("successfully logged in usr {}", request.usrname());
        return loginResponseMapper.toDto(token);
    }


    /**
     * used only for dev to not have to fiddle in the database directly. it also creates a client if it's not existing,
     * so with a first call of registering a user, teh returned user and client can be used to create data
     *
     * @param client
     * @param usrname
     * @param password
     * @return RegisterDto
     */
    @Transactional
    public RegisterResponseDto register(String client, String usrname, String password) {

        Optional<Usr> existingUsr = usrService.findByClientAndUsrname(client, usrname);
        if (existingUsr.isPresent()) {
            throw new UsrAlreadyExistingException();
        }

        Usr usr = new Usr();
        Client clientRef = clientService.getOrCreateClient(client);
        usr.setClient(clientRef);
        usr.setUsrname(usrname);
        String hash = passwordEncoder.encode(password);
        usr.setPassword(hash);

        usrService.create(usr);

        return registerReponseMapper.toDto(usr);
    }
}

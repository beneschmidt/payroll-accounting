package com.schmidt.benedikt.payroll_accounting.service.auth;

import com.schmidt.benedikt.payroll_accounting.domain.Usr;
import com.schmidt.benedikt.payroll_accounting.repository.UsrRepository;
import com.schmidt.benedikt.payroll_accounting.utils.Plogger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final UsrRepository usrRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private static final Plogger log = Plogger.get();

    public AuthenticationService(UsrRepository usrRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService) {
        this.usrRepository = usrRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String login(String client, String usrname, String rawPassword) {
        Usr user = usrRepository.findByClientAndUsrname(client, usrname)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtService.generateToken(user);
        log.info("user {} logged in", usrname);
        return token;
    }

    public Usr register(String client, String usrname, String password) {
        Usr usr = new Usr();
        usr.setClient(client);
        usr.setUsrname(usrname);
        String hash = passwordEncoder.encode(password);
        usr.setPassword(hash);

        return usrRepository.save(usr);
    }
}

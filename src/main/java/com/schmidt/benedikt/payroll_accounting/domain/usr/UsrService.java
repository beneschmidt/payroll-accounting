package com.schmidt.benedikt.payroll_accounting.domain.usr;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsrService {


    private final UsrRepository usrRepository;
    private final EntityManager entityManager;

    public UsrService(UsrRepository usrRepository, EntityManager entityManager) {
        this.usrRepository = usrRepository;
        this.entityManager = entityManager;
    }

    public Optional<Usr> findByClientAndUsrname(String client, String usrname) {
        Client clientRef = entityManager.getReference(Client.class, client);
        return usrRepository.findByClientAndUsrname(clientRef, usrname);
    }

    public Optional<Usr> findById(Long id) {
        return usrRepository.findById(id);
    }

    public Usr create(Usr usr) {
        return usrRepository.save(usr);
    }
}

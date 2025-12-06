package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.domain.Client;
import com.schmidt.benedikt.payroll_accounting.domain.Usr;
import com.schmidt.benedikt.payroll_accounting.repository.UsrRepository;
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

    public Optional<Usr> getUsr(String client, String usrname) {
        Client clientRef = entityManager.getReference(Client.class, client);
        return usrRepository.findByClientAndUsrname(clientRef, usrname);
    }
}

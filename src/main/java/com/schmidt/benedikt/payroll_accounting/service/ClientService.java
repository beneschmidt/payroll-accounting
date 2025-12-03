package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.dto.ClientDto;
import com.schmidt.benedikt.payroll_accounting.mapper.ClientMapper;
import com.schmidt.benedikt.payroll_accounting.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository repo;
    private final ClientMapper mapper;

    public ClientService(ClientRepository repo, ClientMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    public List<ClientDto> getClients() {
        return repo.findAll().stream().map(mapper::toDto).toList();
    }
}

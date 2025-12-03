package com.schmidt.benedikt.payroll_accounting.mapper;

import com.schmidt.benedikt.payroll_accounting.domain.Client;
import com.schmidt.benedikt.payroll_accounting.dto.ClientDto;
import org.springframework.stereotype.Service;

@Service
public class ClientMapper {

    public ClientDto toDto(Client client) {
        return new ClientDto(client.getName());
    }

    public Client fromDto(ClientDto clientDto) {
        Client client = new Client();
        client.setName(clientDto.name());
        return client;
    }
}

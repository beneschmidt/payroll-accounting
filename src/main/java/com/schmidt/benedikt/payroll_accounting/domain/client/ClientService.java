package com.schmidt.benedikt.payroll_accounting.domain.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ClientService {

    private final static Logger LOGGER = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Optional<Client> getClient(String client) {
        return clientRepository.findById(client);
    }

    public Optional<Client> findById(String client) {
        return clientRepository.findById(client);
    }

    public Client getOrCreateClient(String client) {
        return clientRepository.findById(client).orElseGet(() -> {
            Client newClient = new Client();
            newClient.setName(client);
            clientRepository.save(newClient);
            LOGGER.info("saved new client: {}, because it was not existing", client);
            return newClient;
        });
    }
}

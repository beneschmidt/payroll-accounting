package com.schmidt.benedikt.payroll_accounting.controller;

import com.schmidt.benedikt.payroll_accounting.dto.ClientDto;
import com.schmidt.benedikt.payroll_accounting.service.ClientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClientDto> getClients(){
        return service.getClients();
    }
}

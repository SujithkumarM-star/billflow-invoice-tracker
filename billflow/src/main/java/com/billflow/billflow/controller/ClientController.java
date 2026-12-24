package com.billflow.billflow.controller;

import com.billflow.billflow.model.Client;
import com.billflow.billflow.repository.ClientRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientRepository clientRepo;

    public ClientController(ClientRepository clientRepo) {
        this.clientRepo = clientRepo;
    }

    @PostMapping
    public Client createClient(@RequestBody Client client) {
        return clientRepo.save(client);
    }

    @GetMapping
    public List<Client> getAllClients() {
        return clientRepo.findAll();
    }
}
package com.portfolio.secureauth.controller;

import com.portfolio.secureauth.dto.request.ClientRegisterRequest;
import com.portfolio.secureauth.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AdminController {

    private final ClientService clientService;

    public AdminController(ClientService clientService) { this.clientService = clientService; }

    @PostMapping("/admin/clients")
    public Map<String, String> registerClient(@Valid @RequestBody ClientRegisterRequest r) {
        String secret = clientService.register(r.clientId(), r.scopes());
        return Map.of("clientId", r.clientId(), "clientSecret", secret);
    }
}
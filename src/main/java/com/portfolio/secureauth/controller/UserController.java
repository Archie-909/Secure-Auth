package com.portfolio.secureauth.controller;

import com.portfolio.secureauth.dto.request.*;
import com.portfolio.secureauth.dto.response.LoginResponse;
import com.portfolio.secureauth.dto.response.TokenResponse;
import com.portfolio.secureauth.dto.response.UserResponse;
import com.portfolio.secureauth.service.AuthService;
import com.portfolio.secureauth.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class UserController {

    private final AuthService authService;
    private final ClientService clientService;
    public UserController(AuthService authService, ClientService clientService){
        this.authService = authService;
        this.clientService = clientService;
    }
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerNewUser(@Valid @RequestBody RegisterRequest request){
       UserResponse created =  authService.register(request);
       return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest r) { return authService.refresh(r.refreshToken()); }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest r) {
        authService.logout(r.refreshToken());
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/token")
    public TokenResponse token(@Valid @RequestBody ClientTokenRequest r) {
        return clientService.token(r.clientId(), r.clientSecret());
    }
}

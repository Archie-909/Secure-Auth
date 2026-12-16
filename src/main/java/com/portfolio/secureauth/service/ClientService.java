package com.portfolio.secureauth.service;

import com.portfolio.secureauth.dto.response.TokenResponse;
import com.portfolio.secureauth.entity.ServiceClient;
import com.portfolio.secureauth.repository.ServiceClientRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

@Service
public class ClientService {
    private final ServiceClientRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final SecureRandom random = new SecureRandom();

   public ClientService(ServiceClientRepository repo, PasswordEncoder encoder,JwtService jwt){
       this.repo = repo;
       this.encoder = encoder;
       this.jwt=jwt;
   }

    public String register(String clientId, String scopes) {
        byte[] b = new byte[32]; random.nextBytes(b);
        String rawSecret = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
        repo.save(new ServiceClient(clientId, encoder.encode(rawSecret), scopes));
        return rawSecret;               // shown ONCE, never retrievable again
    }

    public TokenResponse token(String clientId, String secret) {
        ServiceClient c = repo.findByClientId(clientId)
                .filter(ServiceClient::isEnabled)
                .filter(x -> encoder.matches(secret, x.getSecretHash()))
                .orElseThrow(() -> new BadCredentialsException("Invalid client"));
        List<String> scopes = c.getScopes() == null ? List.of() : List.of(c.getScopes().split(","));
        return new TokenResponse(jwt.generateServiceToken(c.getClientId(), scopes),
                null, "Bearer", jwt.getAccessTtlSeconds());
    }
}

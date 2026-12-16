package com.portfolio.secureauth.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "service_clients")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ServiceClient {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String clientId;

    @Column(nullable = false)
    private String secretHash;          // BCrypt, same reasoning as passwords

    private String scopes;              // e.g. "orders.read,orders.write"
    private boolean enabled = true;

    public ServiceClient(String clientId, String secretHash, String scopes) {
        this.clientId = clientId; this.secretHash = secretHash; this.scopes = scopes;
    }
}



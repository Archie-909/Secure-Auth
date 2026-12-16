package com.portfolio.secureauth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;


@Service
public class JwtService {
    private final SecretKey key;
    private final long accessTtlMinutes;

    public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.access-ttl-minutes}") long accessTtlMinutes){
        this.key= Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)) ;
        this.accessTtlMinutes =accessTtlMinutes;
    }

    public String generateAccessToken(UserDetails user){
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("roles", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTtlMinutes, ChronoUnit.MINUTES)))
                .signWith(key)
                .compact();
    }
    public long getAccessTtlSeconds(){return accessTtlMinutes*60;}

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();   // throws JwtException if bad/expired
    }
    public String generateServiceToken(String clientId, List<String> scopes) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(clientId)
                .claim("roles", List.of("ROLE_SERVICE"))
                .claim("scope", scopes)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTtlMinutes, ChronoUnit.MINUTES)))
                .signWith(key).compact();
    }
}

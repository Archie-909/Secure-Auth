package com.portfolio.secureauth.service;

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
                .claim("user", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTtlMinutes, ChronoUnit.MINUTES)))
                .signWith(key)
                .compact();
    }
    public long getAccessTtlSeconds(){return accessTtlMinutes*60;}
}

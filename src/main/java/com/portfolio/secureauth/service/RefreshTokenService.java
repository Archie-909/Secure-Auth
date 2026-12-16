package com.portfolio.secureauth.service;

import com.portfolio.secureauth.entity.RefreshToken;
import com.portfolio.secureauth.entity.Users;
import com.portfolio.secureauth.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;


@Service
public class RefreshTokenService {
    private static final long REFRESH_TTL_DAYS=7;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository){
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public String issue(Users user){
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(sha256(raw),user,Instant.now().plus(REFRESH_TTL_DAYS,ChronoUnit.DAYS)));
        return raw;
    }

    @Transactional
    public Users consume(String raw){
        RefreshToken t = refreshTokenRepository.findByTokenHash(sha256(raw))
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        if(t.isRevoked() ||t.getExpiresAt().isBefore(Instant.now())){
            throw new BadCredentialsException("Invalid refresh token");
        }
        t.setRevoked(true);
        return t.getUser();
    }

    @Transactional
    public void revoke(String raw){
        refreshTokenRepository.findByTokenHash(sha256(raw))
                .ifPresent(t -> t.setRevoked(true));
    }

    private static String sha256(String s){
        try{
            byte[] d=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        }catch (NoSuchAlgorithmException e ){
            throw new IllegalStateException(e);
        }
    }
}

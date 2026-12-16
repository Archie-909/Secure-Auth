package com.portfolio.secureauth.repository;

import com.portfolio.secureauth.entity.RefreshToken;
import com.portfolio.secureauth.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> user(Users user);
}

package com.portfolio.secureauth.dto.response;

public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn) {}

package com.portfolio.secureauth.dto.response;

import jakarta.validation.constraints.NotBlank;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {}

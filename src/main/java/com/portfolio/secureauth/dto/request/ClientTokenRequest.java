package com.portfolio.secureauth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ClientTokenRequest(@NotBlank String clientId, @NotBlank String clientSecret) {}


package com.portfolio.secureauth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ClientRegisterRequest(@NotBlank String clientId, String scopes) {}

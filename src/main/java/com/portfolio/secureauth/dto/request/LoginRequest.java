package com.portfolio.secureauth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String userName, @NotBlank String password) {
    public Object uset() {
        return null;
    }
}


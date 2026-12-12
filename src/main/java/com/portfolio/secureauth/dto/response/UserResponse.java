package com.portfolio.secureauth.dto.response;

import java.util.UUID;

public record UserResponse(UUID id,String userName,String email) { }

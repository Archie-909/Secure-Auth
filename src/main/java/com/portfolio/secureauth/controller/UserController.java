package com.portfolio.secureauth.controller;

import com.portfolio.secureauth.dto.request.RegisterRequest;
import com.portfolio.secureauth.dto.response.UserResponse;
import com.portfolio.secureauth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class UserController {

    private final AuthService authService;
    UserController(AuthService authService){
        this.authService = authService;
    }
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerNewUser(@Valid @RequestBody RegisterRequest request){
       UserResponse created =  authService.register(request);
       return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}

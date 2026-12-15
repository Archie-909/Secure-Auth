package com.portfolio.secureauth.service;

import com.portfolio.secureauth.dto.request.LoginRequest;
import com.portfolio.secureauth.dto.request.RegisterRequest;
import com.portfolio.secureauth.dto.response.LoginResponse;
import com.portfolio.secureauth.dto.response.UserResponse;
import com.portfolio.secureauth.entity.Role;
import com.portfolio.secureauth.entity.Users;
import com.portfolio.secureauth.exception.DuplicateResourceException;
import com.portfolio.secureauth.repository.RoleRepository;
import com.portfolio.secureauth.repository.UsersRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UsersRepository usersRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    AuthService(UsersRepository usersRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService){
        this.usersRepository =usersRepository;
        this.roleRepository =roleRepository;
        this.passwordEncoder =passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request){
        if(usersRepository.existsByUserName(request.userName())){
            throw new DuplicateResourceException("User already exists !");
        }
        if(usersRepository.existsByEmail(request.email())){
            throw new DuplicateResourceException("Email already exists!");
        }
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("ROLE_USER not seeded"));
        Users user = new Users(request.userName(),request.email(),passwordEncoder.encode(request.password()));
        user.getUserRole().add(userRole);
        Users saved =usersRepository.save(user);

        return new UserResponse(saved.getId(),saved.getUserName(),saved.getEmail());
    }

    public LoginResponse login(LoginRequest request){
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.userName(),request.password()));
        String token = jwtService.generateAccessToken((UserDetails) auth.getPrincipal());
        return new LoginResponse(token,"Bearer", jwtService.getAccessTtlSeconds());
    }
}

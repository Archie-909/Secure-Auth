package com.portfolio.secureauth.service;

import com.portfolio.secureauth.dto.request.RegisterRequest;
import com.portfolio.secureauth.dto.response.UserResponse;
import com.portfolio.secureauth.entity.Role;
import com.portfolio.secureauth.entity.Users;
import com.portfolio.secureauth.exception.DuplicateResourceException;
import com.portfolio.secureauth.repository.RoleRepository;
import com.portfolio.secureauth.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UsersRepository usersRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    AuthService(UsersRepository usersRepository,RoleRepository roleRepository,PasswordEncoder passwordEncoder){
        this.usersRepository =usersRepository;
        this.roleRepository =roleRepository;
        this.passwordEncoder =passwordEncoder;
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
}

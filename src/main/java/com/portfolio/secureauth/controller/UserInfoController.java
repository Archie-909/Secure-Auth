package com.portfolio.secureauth.controller;

import com.portfolio.secureauth.entity.Users;
import com.portfolio.secureauth.repository.UsersRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class UserInfoController {

    private final UsersRepository usersRepository;

    public UserInfoController(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    @GetMapping("/users/me")
    public Map<String, Object> me(Authentication auth) {
        return Map.of("userName", auth.getName(),
                "roles", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    @GetMapping("/admin/users")
    public List<String> allUsers() {
        return usersRepository.findAll().stream().map(Users::getUserName).toList();
    }
}
package com.portfolio.secureauth.service;

import com.portfolio.secureauth.entity.Role;
import com.portfolio.secureauth.entity.Users;
import com.portfolio.secureauth.repository.UsersRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsersRepository usersRepository;

    public CustomUserDetailsService(UsersRepository usersRepository){
        this.usersRepository=usersRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Users u = usersRepository.findByUserName(username).
                orElseThrow(() -> new UsernameNotFoundException("No user found with this user name! "));
        return User.withUsername(u.getUserName())
                .password(u.getPasswordHash())
                .authorities(u.getUserRole().stream().map(Role::getName).toArray(String[] ::new ))
                .disabled(!u.isEnabled())
                .accountLocked(u.isLocked())
                .build();
    }
}

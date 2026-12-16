package com.portfolio.secureauth.config;

import com.portfolio.secureauth.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) { this.jwtService = jwtService; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String header = req.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parse(header.substring(7));
                List<String> roles = claims.get("roles", List.class);
                if (roles == null) roles = List.of();          // null-safe
                var authorities = roles.stream().map(SimpleGrantedAuthority::new).toList();
                List<String> scopes = claims.get("scope", List.class);
                if (scopes == null) scopes = List.of();
                var all = new ArrayList<GrantedAuthority>(authorities);
                scopes.forEach(s -> all.add(new SimpleGrantedAuthority("SCOPE_" + s)));

                var auth = new UsernamePasswordAuthenticationToken(claims.getSubject(), null, all);
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                SecurityContextHolder.clearContext();   // invalid token: stay anonymous
            }
        }
        chain.doFilter(req, res);   // always continue; AuthorizationFilter decides
    }
}

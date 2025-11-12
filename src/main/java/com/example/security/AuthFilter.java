package com.example.security;

import com.example.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthFilter extends OncePerRequestFilter {

    private final SimpleTokenService tokenService;

    public AuthFilter(SimpleTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader("X-Auth-Token");
        if (token != null) {
            User user = tokenService.getUserFromToken(token);
            if (user != null) {
                request.setAttribute("authUser", user);
            }
        }
        filterChain.doFilter(request, response);
    }
}

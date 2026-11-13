package com.example.vessel.service;

import com.example.vessel.controller.dto.request.LoginRequest;
import com.example.vessel.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager    authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Takes in user & pw and creates an Authentication Object -> authenticate
     * -> generates a new Authentication Object with valid authority
     * @param request
     * @return
     */
    public String login(LoginRequest request) {
        // authentication is new authentication value with username & pw
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        // calls generateToken with username cast to userdetails
        return jwtService.generateToken((UserDetails) authentication.getPrincipal());
    }
}
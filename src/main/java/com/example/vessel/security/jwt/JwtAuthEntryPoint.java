package com.example.vessel.security.jwt;

import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * entry point for JWT authentication
 */
@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(
            jakarta.servlet.http.HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            org.springframework.security.core.AuthenticationException authException)
            throws IOException {
        response.sendError(
                jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED,
                "Unauthorized");
    }
}

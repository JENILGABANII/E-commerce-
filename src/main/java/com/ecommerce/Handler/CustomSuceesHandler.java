package com.ecommerce.Handler;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CustomSuceesHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException {
        String role = authentication.getAuthorities().toString();

        if (role.contains("ADMIN")) {
            response.sendRedirect("/admin/dashboard");
        } else if (role.contains("USER")) {
            response.sendRedirect("/home");
        } else {
            response.sendRedirect("/login?error");
        }
    }
}
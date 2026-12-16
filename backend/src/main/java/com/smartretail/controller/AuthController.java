package com.smartretail.controller;

import com.smartretail.dto.AuthDTO;
import com.smartretail.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public AuthDTO.UserProfile signup(@RequestBody AuthDTO.SignupRequest request) {
        return authService.signup(request);
    }

    @PostMapping("/login")
    public AuthDTO.UserProfile login(@RequestBody AuthDTO.LoginRequest request, HttpSession session) {
        return authService.login(request, session);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        authService.logout(session);
        return Map.of("message", "Logged out successfully.");
    }

    @GetMapping("/me")
    public AuthDTO.UserProfile me(HttpSession session) {
        return authService.getProfile(session);
    }
}

package com.secondhand.backend.controller;

import com.secondhand.backend.dto.request.LoginRequest;
import com.secondhand.backend.dto.request.RegisterRequest;
import com.secondhand.backend.dto.response.LoginResponse;
import com.secondhand.backend.dto.response.UserResponse;
import com.secondhand.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }
}

package com.ap.SecondHandBackend.controller;

import com.ap.SecondHandBackend.dto.request.LoginRequest;
import com.ap.SecondHandBackend.dto.request.RegisterRequest;
import com.ap.SecondHandBackend.dto.response.UserResponse;
import com.ap.SecondHandBackend.service.AuthService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {


    private final AuthService authService;


    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @RequestBody RegisterRequest request
    ){

        return ResponseEntity.ok(
                authService.register(request)
        );
    }



    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(
            @RequestBody LoginRequest request
    ){

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

}
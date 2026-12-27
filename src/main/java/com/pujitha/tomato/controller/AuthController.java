package com.pujitha.tomato.controller;

import com.pujitha.tomato.dto.RegisterRequest;
import com.pujitha.tomato.dto.AuthResponse;
import com.pujitha.tomato.dto.LoginRequest;
import com.pujitha.tomato.dto.LoginResponse;

import com.pujitha.tomato.service.UserService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request) {

        return userService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return userService.login(request);
    }
}
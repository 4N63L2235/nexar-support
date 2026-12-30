
package com.nexar.nexar.auth.controller;

import com.nexar.nexar.auth.dto.LoginRequest;
import com.nexar.nexar.auth.dto.LoginResponse;
import com.nexar.nexar.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }
}


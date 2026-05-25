package com.example.maintenance.controller;

import com.example.maintenance.converter.UserConverter;
import com.example.maintenance.dto.AuthResponseDTO;
import com.example.maintenance.dto.UserDTO;
import com.example.maintenance.dto.UserLoginDTO;
import com.example.maintenance.dto.UserRegisterDTO;
import com.example.maintenance.service.AuthService;
import com.example.maintenance.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CurrentUserService currentUserService;
    private final UserConverter userConverter;

    public AuthController(AuthService authService,
                          CurrentUserService currentUserService,
                          UserConverter userConverter) {
        this.authService = authService;
        this.currentUserService = currentUserService;
        this.userConverter = userConverter;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody UserRegisterDTO dto) {
        return ResponseEntity.ok(authService.register(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody UserLoginDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> me() {
        return ResponseEntity.ok(userConverter.toDto(currentUserService.getCurrentUser()));
    }
}

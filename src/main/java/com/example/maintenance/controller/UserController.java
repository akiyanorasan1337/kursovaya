package com.example.maintenance.controller;

import com.example.maintenance.dto.AuthResponseDTO;
import com.example.maintenance.dto.PasswordChangeDTO;
import com.example.maintenance.dto.UserDTO;
import com.example.maintenance.dto.UserUpdateDTO;
import com.example.maintenance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> me() {
        return ResponseEntity.ok(userService.getCurrent());
    }

    @PutMapping("/me")
    public ResponseEntity<AuthResponseDTO> updateMe(@Valid @RequestBody UserUpdateDTO dto) {
        return ResponseEntity.ok(userService.updateProfile(dto));
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody PasswordChangeDTO dto) {
        userService.changePassword(dto);
        return ResponseEntity.noContent().build();
    }
}

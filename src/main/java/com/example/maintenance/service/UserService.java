package com.example.maintenance.service;

import com.example.maintenance.converter.UserConverter;
import com.example.maintenance.dto.AuthResponseDTO;
import com.example.maintenance.dto.PasswordChangeDTO;
import com.example.maintenance.dto.UserDTO;
import com.example.maintenance.dto.UserUpdateDTO;
import com.example.maintenance.entity.User;
import com.example.maintenance.exception.ValidationException;
import com.example.maintenance.repository.UserRepository;
import com.example.maintenance.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserConverter userConverter;
    private final CurrentUserService currentUserService;
    private final JwtTokenProvider tokenProvider;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       UserConverter userConverter,
                       CurrentUserService currentUserService,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userConverter = userConverter;
        this.currentUserService = currentUserService;
        this.tokenProvider = tokenProvider;
    }

    @Transactional(readOnly = true)
    public UserDTO getCurrent() {
        return userConverter.toDto(currentUserService.getCurrentUser());
    }

    @Transactional
    public AuthResponseDTO updateProfile(UserUpdateDTO dto) {
        User user = currentUserService.getCurrentUser();

        boolean usernameChanged = !user.getUsername().equals(dto.getUsername());
        boolean emailChanged = !user.getEmail().equals(dto.getEmail());

        if (usernameChanged && userRepository.existsByUsername(dto.getUsername())) {
            throw new ValidationException("auth.username.taken");
        }
        if (emailChanged && userRepository.existsByEmail(dto.getEmail())) {
            throw new ValidationException("auth.email.taken");
        }

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user = userRepository.save(user);

        String token = tokenProvider.generateToken(user.getUsername(), user.getId());

        return AuthResponseDTO.builder()
                .token(token)
                .tokenType("Bearer")
                .user(userConverter.toDto(user))
                .build();
    }

    @Transactional
    public void changePassword(PasswordChangeDTO dto) {
        User user = currentUserService.getCurrentUser();

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new ValidationException("auth.invalid.credentials");
        }
        if (dto.getCurrentPassword().equals(dto.getNewPassword())) {
            throw new ValidationException("auth.password.same");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }
}

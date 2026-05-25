package com.example.maintenance.service;

import com.example.maintenance.converter.UserConverter;
import com.example.maintenance.dto.AuthResponseDTO;
import com.example.maintenance.dto.UserLoginDTO;
import com.example.maintenance.dto.UserRegisterDTO;
import com.example.maintenance.entity.User;
import com.example.maintenance.exception.ValidationException;
import com.example.maintenance.repository.UserRepository;
import com.example.maintenance.security.CustomUserDetails;
import com.example.maintenance.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserConverter userConverter;
    private final DefaultDataProvider defaultDataProvider;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       UserConverter userConverter,
                       DefaultDataProvider defaultDataProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userConverter = userConverter;
        this.defaultDataProvider = defaultDataProvider;
    }

    @Transactional
    public AuthResponseDTO register(UserRegisterDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ValidationException("auth.username.taken");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ValidationException("auth.email.taken");
        }

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .roles(Set.of("USER"))
                .build();

        user = userRepository.save(user);
        defaultDataProvider.seedTemplatesFor(user);

        String token = tokenProvider.generateToken(user.getUsername(), user.getId());

        return AuthResponseDTO.builder()
                .token(token)
                .tokenType("Bearer")
                .user(userConverter.toDto(user))
                .build();
    }

    public AuthResponseDTO login(UserLoginDTO dto) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
            );
            CustomUserDetails details = (CustomUserDetails) auth.getPrincipal();
            User user = userRepository.findByUsername(details.getUsername())
                    .orElseThrow(() -> new ValidationException("auth.user.notFound"));

            String token = tokenProvider.generateToken(user.getUsername(), user.getId());

            return AuthResponseDTO.builder()
                    .token(token)
                    .tokenType("Bearer")
                    .user(userConverter.toDto(user))
                    .build();
        } catch (BadCredentialsException ex) {
            throw new ValidationException("auth.invalid.credentials");
        }
    }
}

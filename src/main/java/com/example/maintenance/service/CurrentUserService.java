package com.example.maintenance.service;

import com.example.maintenance.entity.User;
import com.example.maintenance.exception.ResourceNotFoundException;
import com.example.maintenance.repository.UserRepository;
import com.example.maintenance.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResourceNotFoundException("auth.user.notFound");
        }
        Object principal = auth.getPrincipal();
        if (!(principal instanceof CustomUserDetails details)) {
            throw new ResourceNotFoundException("auth.user.notFound");
        }
        return userRepository.findById(details.getId())
                .orElseThrow(() -> new ResourceNotFoundException("auth.user.notFound"));
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}

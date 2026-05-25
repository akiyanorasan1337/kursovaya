package com.example.maintenance.converter;

import com.example.maintenance.dto.UserDTO;
import com.example.maintenance.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserConverter {

    public UserDTO toDto(User user) {
        if (user == null) return null;
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles())
                .build();
    }
}

package com.example.maintenance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordChangeDTO {

    @NotBlank(message = "{validation.password.notBlank}")
    private String currentPassword;

    @NotBlank(message = "{validation.password.notBlank}")
    @Size(min = 6, max = 100, message = "{validation.password.size}")
    private String newPassword;
}

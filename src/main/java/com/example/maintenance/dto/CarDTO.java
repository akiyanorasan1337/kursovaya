package com.example.maintenance.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarDTO {

    private Long id;

    @NotBlank(message = "{validation.brand.notBlank}")
    @Size(max = 50)
    private String brand;

    @NotBlank(message = "{validation.model.notBlank}")
    @Size(max = 50)
    private String model;

    @Min(value = 1900, message = "{validation.year.min}")
    @Max(value = 2100, message = "{validation.year.max}")
    private Integer year;

    @Min(value = 0, message = "{validation.mileage.min}")
    private Integer currentMileage;

    private Long ownerId;
}

package com.example.maintenance.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaintenanceRuleDTO {

    private Long id;

    @NotBlank(message = "{validation.rule.name.notBlank}")
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull
    @Min(value = 1, message = "{validation.interval.min}")
    private Integer mileageIntervalKm;

    @NotNull
    @Min(value = 1, message = "{validation.interval.min}")
    private Integer timeIntervalMonths;

    private Set<Long> sparePartIds;

    private Set<SparePartDTO> spareParts;
}

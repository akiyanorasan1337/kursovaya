package com.example.maintenance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceRecordDTO {

    private Long id;

    @NotNull
    private Long carId;

    @NotNull
    private Long maintenanceRuleId;

    private String maintenanceRuleName;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfService;

    @NotNull
    @Min(value = 0, message = "{validation.mileage.min}")
    private Integer mileageAtService;

    private BigDecimal totalCost;

    @Size(max = 500)
    private String notes;
}

package com.example.maintenance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpcomingMaintenanceDTO {

    public enum Status { OVERDUE, URGENT, UPCOMING, OK }

    private Long ruleId;
    private String ruleName;
    private String ruleDescription;

    private Integer mileageIntervalKm;
    private Integer timeIntervalMonths;

    private Integer dueAtMileage;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueAtDate;

    private Integer kmRemaining;
    private Long daysRemaining;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate lastServiceDate;

    private Integer lastServiceMileage;

    private BigDecimal estimatedCost;
    private List<SparePartDTO> spareParts;

    private Status status;

    public int getStatusOrder() {
        if (status == null) return 99;
        return switch (status) {
            case OVERDUE -> 0;
            case URGENT -> 1;
            case UPCOMING -> 2;
            case OK -> 3;
        };
    }
}

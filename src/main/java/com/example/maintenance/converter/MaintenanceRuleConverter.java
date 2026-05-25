package com.example.maintenance.converter;

import com.example.maintenance.dto.MaintenanceRuleDTO;
import com.example.maintenance.entity.MaintenanceRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class MaintenanceRuleConverter {

    @Autowired
    private SparePartConverter sparePartConverter;

    public MaintenanceRuleDTO toDto(MaintenanceRule rule) {
        if (rule == null) return null;
        return MaintenanceRuleDTO.builder()
                .id(rule.getId())
                .name(rule.getName())
                .description(rule.getDescription())
                .mileageIntervalKm(rule.getMileageIntervalKm())
                .timeIntervalMonths(rule.getTimeIntervalMonths())
                .spareParts(rule.getSpareParts().stream()
                        .map(sparePartConverter::toDto)
                        .collect(Collectors.toSet()))
                .build();
    }

    public MaintenanceRule toEntity(MaintenanceRuleDTO dto) {
        if (dto == null) return null;
        return MaintenanceRule.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .mileageIntervalKm(dto.getMileageIntervalKm())
                .timeIntervalMonths(dto.getTimeIntervalMonths())
                .build();
    }

    public void updateEntity(MaintenanceRule target, MaintenanceRuleDTO dto) {
        if (dto.getName() != null) target.setName(dto.getName());
        if (dto.getDescription() != null) target.setDescription(dto.getDescription());
        if (dto.getMileageIntervalKm() != null) target.setMileageIntervalKm(dto.getMileageIntervalKm());
        if (dto.getTimeIntervalMonths() != null) target.setTimeIntervalMonths(dto.getTimeIntervalMonths());
    }
}

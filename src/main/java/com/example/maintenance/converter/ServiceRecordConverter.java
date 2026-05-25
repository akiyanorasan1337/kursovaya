package com.example.maintenance.converter;

import com.example.maintenance.dto.ServiceRecordDTO;
import com.example.maintenance.entity.Car;
import com.example.maintenance.entity.MaintenanceRule;
import com.example.maintenance.entity.ServiceRecord;
import org.springframework.stereotype.Component;

@Component
public class ServiceRecordConverter {

    public ServiceRecordDTO toDto(ServiceRecord r) {
        if (r == null) return null;
        return ServiceRecordDTO.builder()
                .id(r.getId())
                .carId(r.getCar().getId())
                .maintenanceRuleId(r.getMaintenanceRule().getId())
                .maintenanceRuleName(r.getMaintenanceRule().getName())
                .dateOfService(r.getDateOfService())
                .mileageAtService(r.getMileageAtService())
                .totalCost(r.getTotalCost())
                .notes(r.getNotes())
                .build();
    }

    public ServiceRecord toEntity(ServiceRecordDTO dto, Car car, MaintenanceRule rule) {
        if (dto == null) return null;
        return ServiceRecord.builder()
                .id(dto.getId())
                .car(car)
                .maintenanceRule(rule)
                .dateOfService(dto.getDateOfService())
                .mileageAtService(dto.getMileageAtService())
                .totalCost(dto.getTotalCost())
                .notes(dto.getNotes())
                .build();
    }
}

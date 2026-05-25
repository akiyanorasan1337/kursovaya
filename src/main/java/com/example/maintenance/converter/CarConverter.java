package com.example.maintenance.converter;

import com.example.maintenance.dto.CarDTO;
import com.example.maintenance.entity.Car;
import com.example.maintenance.entity.User;
import org.springframework.stereotype.Component;

@Component
public class CarConverter {

    public CarDTO toDto(Car car) {
        if (car == null) return null;
        return CarDTO.builder()
                .id(car.getId())
                .brand(car.getBrand())
                .model(car.getModel())
                .year(car.getYear())
                .currentMileage(car.getCurrentMileage())
                .ownerId(car.getOwner() != null ? car.getOwner().getId() : null)
                .build();
    }

    public Car toEntity(CarDTO dto, User owner) {
        if (dto == null) return null;
        return Car.builder()
                .id(dto.getId())
                .brand(dto.getBrand())
                .model(dto.getModel())
                .year(dto.getYear())
                .currentMileage(dto.getCurrentMileage())
                .owner(owner)
                .build();
    }

    public void updateEntity(Car target, CarDTO dto) {
        if (dto.getBrand() != null) target.setBrand(dto.getBrand());
        if (dto.getModel() != null) target.setModel(dto.getModel());
        if (dto.getYear() != null) target.setYear(dto.getYear());
        if (dto.getCurrentMileage() != null) target.setCurrentMileage(dto.getCurrentMileage());
    }
}

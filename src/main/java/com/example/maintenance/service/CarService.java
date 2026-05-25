package com.example.maintenance.service;

import com.example.maintenance.converter.CarConverter;
import com.example.maintenance.dto.CarDTO;
import com.example.maintenance.entity.Car;
import com.example.maintenance.entity.User;
import com.example.maintenance.exception.AccessDeniedException;
import com.example.maintenance.exception.ResourceNotFoundException;
import com.example.maintenance.exception.ValidationException;
import com.example.maintenance.repository.CarRepository;
import com.example.maintenance.repository.MaintenanceRuleRepository;
import com.example.maintenance.repository.SparePartRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final CarConverter carConverter;
    private final CurrentUserService currentUserService;
    private final CarTemplateCloner templateCloner;
    private final MaintenanceRuleRepository ruleRepository;
    private final SparePartRepository sparePartRepository;

    public CarService(CarRepository carRepository,
                      CarConverter carConverter,
                      CurrentUserService currentUserService,
                      CarTemplateCloner templateCloner,
                      MaintenanceRuleRepository ruleRepository,
                      SparePartRepository sparePartRepository) {
        this.carRepository = carRepository;
        this.carConverter = carConverter;
        this.currentUserService = currentUserService;
        this.templateCloner = templateCloner;
        this.ruleRepository = ruleRepository;
        this.sparePartRepository = sparePartRepository;
    }

    @Transactional(readOnly = true)
    public List<CarDTO> getMyCars() {
        Long userId = currentUserService.getCurrentUserId();
        return carRepository.findByOwnerId(userId, Sort.by("brand").ascending())
                .stream()
                .map(carConverter::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CarDTO getCarById(Long id) {
        return carConverter.toDto(findOwnedCar(id));
    }

    @Transactional
    public CarDTO createCar(CarDTO dto) {
        User owner = currentUserService.getCurrentUser();
        Car car = carConverter.toEntity(dto, owner);
        car.setId(null);
        if (car.getCurrentMileage() == null) car.setCurrentMileage(0);
        Car saved = carRepository.save(car);
        templateCloner.cloneTemplatesIntoCar(owner, saved);
        return carConverter.toDto(saved);
    }

    @Transactional
    public CarDTO updateCar(Long id, CarDTO dto) {
        Car car = findOwnedCar(id);
        if (dto.getCurrentMileage() != null
                && dto.getCurrentMileage() < car.getCurrentMileage()) {
            throw new ValidationException("car.mileage.invalid");
        }
        carConverter.updateEntity(car, dto);
        return carConverter.toDto(carRepository.save(car));
    }

    @Transactional
    public void deleteCar(Long id) {
        Car car = findOwnedCar(id);
        ruleRepository.deleteAll(ruleRepository.findByCarId(id));
        sparePartRepository.deleteAll(sparePartRepository.findByCarId(id));
        carRepository.delete(car);
    }

    public Car findOwnedCar(Long carId) {
        Long userId = currentUserService.getCurrentUserId();
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("car.notFound"));
        if (!car.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("car.access.denied");
        }
        return car;
    }
}

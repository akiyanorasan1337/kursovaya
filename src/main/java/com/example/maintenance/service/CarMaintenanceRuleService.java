package com.example.maintenance.service;

import com.example.maintenance.converter.MaintenanceRuleConverter;
import com.example.maintenance.dto.MaintenanceRuleDTO;
import com.example.maintenance.entity.Car;
import com.example.maintenance.entity.MaintenanceRule;
import com.example.maintenance.entity.SparePart;
import com.example.maintenance.exception.ResourceNotFoundException;
import com.example.maintenance.exception.ValidationException;
import com.example.maintenance.repository.MaintenanceRuleRepository;
import com.example.maintenance.repository.SparePartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// CRUD по регламентам конкретной машины (car != null).
@Service
public class CarMaintenanceRuleService {

    private final MaintenanceRuleRepository ruleRepository;
    private final SparePartRepository sparePartRepository;
    private final MaintenanceRuleConverter converter;
    private final CarService carService;

    public CarMaintenanceRuleService(MaintenanceRuleRepository ruleRepository,
                                     SparePartRepository sparePartRepository,
                                     MaintenanceRuleConverter converter,
                                     CarService carService) {
        this.ruleRepository = ruleRepository;
        this.sparePartRepository = sparePartRepository;
        this.converter = converter;
        this.carService = carService;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRuleDTO> getAll(Long carId) {
        carService.findOwnedCar(carId);
        return ruleRepository.findAllByCarIdWithSpareParts(carId)
                .stream().map(converter::toDto).toList();
    }

    @Transactional
    public MaintenanceRuleDTO create(Long carId, MaintenanceRuleDTO dto) {
        Car car = carService.findOwnedCar(carId);

        if (ruleRepository.existsByCarIdAndName(carId, dto.getName())) {
            throw new ValidationException("rule.name.duplicate");
        }

        MaintenanceRule rule = converter.toEntity(dto);
        rule.setId(null);
        rule.setOwner(car.getOwner());
        rule.setCar(car);
        attachParts(rule, carId, dto.getSparePartIds());
        return converter.toDto(ruleRepository.save(rule));
    }

    @Transactional
    public MaintenanceRuleDTO update(Long carId, Long id, MaintenanceRuleDTO dto) {
        carService.findOwnedCar(carId);
        MaintenanceRule rule = ruleRepository.findByIdAndCarIdWithSpareParts(id, carId)
                .orElseThrow(() -> new ResourceNotFoundException("rule.notFound"));

        if (dto.getName() != null && !dto.getName().equals(rule.getName())
                && ruleRepository.existsByCarIdAndName(carId, dto.getName())) {
            throw new ValidationException("rule.name.duplicate");
        }

        converter.updateEntity(rule, dto);
        if (dto.getSparePartIds() != null) {
            attachParts(rule, carId, dto.getSparePartIds());
        }
        return converter.toDto(ruleRepository.save(rule));
    }

    @Transactional
    public void delete(Long carId, Long id) {
        carService.findOwnedCar(carId);
        MaintenanceRule rule = ruleRepository.findByIdAndCarIdWithSpareParts(id, carId)
                .orElseThrow(() -> new ResourceNotFoundException("rule.notFound"));
        ruleRepository.delete(rule);
    }

    private void attachParts(MaintenanceRule rule, Long carId, Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            rule.setSpareParts(new HashSet<>());
            return;
        }
        List<SparePart> parts = sparePartRepository.findByCarIdAndIdIn(carId, ids);
        rule.setSpareParts(new HashSet<>(parts));
    }
}

package com.example.maintenance.service;

import com.example.maintenance.converter.ServiceRecordConverter;
import com.example.maintenance.dto.ServiceRecordDTO;
import com.example.maintenance.entity.Car;
import com.example.maintenance.entity.MaintenanceRule;
import com.example.maintenance.entity.ServiceRecord;
import com.example.maintenance.exception.ResourceNotFoundException;
import com.example.maintenance.repository.CarRepository;
import com.example.maintenance.repository.MaintenanceRuleRepository;
import com.example.maintenance.repository.ServiceRecordRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ServiceRecordService {

    private final ServiceRecordRepository recordRepository;
    private final MaintenanceRuleRepository ruleRepository;
    private final CarRepository carRepository;
    private final CarService carService;
    private final ServiceRecordConverter converter;

    public ServiceRecordService(ServiceRecordRepository recordRepository,
                                MaintenanceRuleRepository ruleRepository,
                                CarRepository carRepository,
                                CarService carService,
                                ServiceRecordConverter converter) {
        this.recordRepository = recordRepository;
        this.ruleRepository = ruleRepository;
        this.carRepository = carRepository;
        this.carService = carService;
        this.converter = converter;
    }

    @Transactional(readOnly = true)
    public Page<ServiceRecordDTO> getHistory(Long carId, Pageable pageable) {
        carService.findOwnedCar(carId);
        return recordRepository.findByCarId(carId, pageable).map(converter::toDto);
    }

    @Transactional
    public ServiceRecordDTO create(ServiceRecordDTO dto) {
        Car car = carService.findOwnedCar(dto.getCarId());

        MaintenanceRule rule = ruleRepository
                .findByIdAndCarIdWithSpareParts(dto.getMaintenanceRuleId(), car.getId())
                .orElseThrow(() -> new ResourceNotFoundException("rule.notFound"));

        if (dto.getTotalCost() == null) {
            BigDecimal sum = rule.getSpareParts().stream()
                    .map(p -> p.getPrice() == null ? BigDecimal.ZERO : p.getPrice())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dto.setTotalCost(sum);
        }

        ServiceRecord record = converter.toEntity(dto, car, rule);
        record.setId(null);

        if (dto.getMileageAtService() > car.getCurrentMileage()) {
            car.setCurrentMileage(dto.getMileageAtService());
            carRepository.save(car);
        }

        return converter.toDto(recordRepository.save(record));
    }

    @Transactional
    public void delete(Long carId, Long recordId) {
        carService.findOwnedCar(carId);
        ServiceRecord record = recordRepository.findByIdAndCarId(recordId, carId)
                .orElseThrow(() -> new ResourceNotFoundException("record.notFound"));
        recordRepository.delete(record);
    }
}

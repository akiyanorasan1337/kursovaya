package com.example.maintenance.service;

import com.example.maintenance.converter.SparePartConverter;
import com.example.maintenance.dto.SparePartDTO;
import com.example.maintenance.entity.Car;
import com.example.maintenance.entity.SparePart;
import com.example.maintenance.exception.ResourceNotFoundException;
import com.example.maintenance.repository.SparePartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// CRUD по запчастям конкретной машины (car != null).
@Service
public class CarSparePartService {

    private final SparePartRepository repository;
    private final SparePartConverter converter;
    private final CarService carService;

    public CarSparePartService(SparePartRepository repository,
                               SparePartConverter converter,
                               CarService carService) {
        this.repository = repository;
        this.converter = converter;
        this.carService = carService;
    }

    @Transactional(readOnly = true)
    public List<SparePartDTO> getAll(Long carId) {
        carService.findOwnedCar(carId);
        return repository.findAllByCarId(carId)
                .stream().map(converter::toDto).toList();
    }

    @Transactional
    public SparePartDTO create(Long carId, SparePartDTO dto) {
        Car car = carService.findOwnedCar(carId);
        SparePart entity = converter.toEntity(dto);
        entity.setId(null);
        entity.setOwner(car.getOwner());
        entity.setCar(car);
        return converter.toDto(repository.save(entity));
    }

    @Transactional
    public SparePartDTO update(Long carId, Long id, SparePartDTO dto) {
        carService.findOwnedCar(carId);
        SparePart p = repository.findByIdAndCarId(id, carId)
                .orElseThrow(() -> new ResourceNotFoundException("sparePart.notFound"));
        converter.updateEntity(p, dto);
        return converter.toDto(repository.save(p));
    }

    @Transactional
    public void delete(Long carId, Long id) {
        carService.findOwnedCar(carId);
        SparePart p = repository.findByIdAndCarId(id, carId)
                .orElseThrow(() -> new ResourceNotFoundException("sparePart.notFound"));
        repository.delete(p);
    }
}

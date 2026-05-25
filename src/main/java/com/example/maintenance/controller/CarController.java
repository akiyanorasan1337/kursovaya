package com.example.maintenance.controller;

import com.example.maintenance.dto.CarDTO;
import com.example.maintenance.dto.UpcomingMaintenanceDTO;
import com.example.maintenance.service.CarService;
import com.example.maintenance.service.MaintenanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;
    private final MaintenanceService maintenanceService;

    public CarController(CarService carService, MaintenanceService maintenanceService) {
        this.carService = carService;
        this.maintenanceService = maintenanceService;
    }

    @GetMapping
    public ResponseEntity<List<CarDTO>> getMyCars() {
        return ResponseEntity.ok(carService.getMyCars());
    }

    @PostMapping
    public ResponseEntity<CarDTO> createCar(@Valid @RequestBody CarDTO dto) {
        CarDTO created = carService.createCar(dto);
        return ResponseEntity.created(URI.create("/api/cars/" + created.getId())).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarDTO> getCar(@PathVariable Long id) {
        return ResponseEntity.ok(carService.getCarById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarDTO> updateCar(@PathVariable Long id,
                                            @Valid @RequestBody CarDTO dto) {
        return ResponseEntity.ok(carService.updateCar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/upcoming-maintenance")
    public ResponseEntity<List<UpcomingMaintenanceDTO>> getUpcoming(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceService.getUpcomingMaintenance(id));
    }
}

package com.example.maintenance.controller;

import com.example.maintenance.dto.MaintenanceRuleDTO;
import com.example.maintenance.service.CarMaintenanceRuleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cars/{carId}/maintenance-rules")
public class CarMaintenanceRuleController {

    private final CarMaintenanceRuleService service;

    public CarMaintenanceRuleController(CarMaintenanceRuleService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceRuleDTO>> list(@PathVariable Long carId) {
        return ResponseEntity.ok(service.getAll(carId));
    }

    @PostMapping
    public ResponseEntity<MaintenanceRuleDTO> create(@PathVariable Long carId,
                                                     @Valid @RequestBody MaintenanceRuleDTO dto) {
        MaintenanceRuleDTO created = service.create(carId, dto);
        return ResponseEntity.created(
                URI.create("/api/cars/" + carId + "/maintenance-rules/" + created.getId())
        ).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceRuleDTO> update(@PathVariable Long carId,
                                                     @PathVariable Long id,
                                                     @Valid @RequestBody MaintenanceRuleDTO dto) {
        return ResponseEntity.ok(service.update(carId, id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long carId, @PathVariable Long id) {
        service.delete(carId, id);
        return ResponseEntity.noContent().build();
    }
}

package com.example.maintenance.controller;

import com.example.maintenance.dto.SparePartDTO;
import com.example.maintenance.service.CarSparePartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cars/{carId}/spare-parts")
public class CarSparePartController {

    private final CarSparePartService service;

    public CarSparePartController(CarSparePartService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<SparePartDTO>> list(@PathVariable Long carId) {
        return ResponseEntity.ok(service.getAll(carId));
    }

    @PostMapping
    public ResponseEntity<SparePartDTO> create(@PathVariable Long carId,
                                               @Valid @RequestBody SparePartDTO dto) {
        SparePartDTO created = service.create(carId, dto);
        return ResponseEntity.created(
                URI.create("/api/cars/" + carId + "/spare-parts/" + created.getId())
        ).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SparePartDTO> update(@PathVariable Long carId,
                                               @PathVariable Long id,
                                               @Valid @RequestBody SparePartDTO dto) {
        return ResponseEntity.ok(service.update(carId, id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long carId, @PathVariable Long id) {
        service.delete(carId, id);
        return ResponseEntity.noContent().build();
    }
}

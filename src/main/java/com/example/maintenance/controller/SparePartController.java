package com.example.maintenance.controller;

import com.example.maintenance.dto.SparePartDTO;
import com.example.maintenance.service.SparePartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/spare-parts")
public class SparePartController {

    private final SparePartService sparePartService;

    public SparePartController(SparePartService sparePartService) {
        this.sparePartService = sparePartService;
    }

    @GetMapping
    public ResponseEntity<List<SparePartDTO>> getAll() {
        return ResponseEntity.ok(sparePartService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SparePartDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sparePartService.getById(id));
    }

    @PostMapping
    public ResponseEntity<SparePartDTO> create(@Valid @RequestBody SparePartDTO dto) {
        SparePartDTO created = sparePartService.create(dto);
        return ResponseEntity.created(URI.create("/api/spare-parts/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SparePartDTO> update(@PathVariable Long id,
                                               @Valid @RequestBody SparePartDTO dto) {
        return ResponseEntity.ok(sparePartService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sparePartService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

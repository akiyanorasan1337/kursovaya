package com.example.maintenance.controller;

import com.example.maintenance.dto.MaintenanceRuleDTO;
import com.example.maintenance.service.MaintenanceRuleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/maintenance-rules")
public class MaintenanceRuleController {

    private final MaintenanceRuleService ruleService;

    public MaintenanceRuleController(MaintenanceRuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceRuleDTO>> getAll() {
        return ResponseEntity.ok(ruleService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceRuleDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ruleService.getById(id));
    }

    @PostMapping
    public ResponseEntity<MaintenanceRuleDTO> create(@Valid @RequestBody MaintenanceRuleDTO dto) {
        MaintenanceRuleDTO created = ruleService.create(dto);
        return ResponseEntity.created(URI.create("/api/maintenance-rules/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceRuleDTO> update(@PathVariable Long id,
                                                     @Valid @RequestBody MaintenanceRuleDTO dto) {
        return ResponseEntity.ok(ruleService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ruleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

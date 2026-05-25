package com.example.maintenance.controller;

import com.example.maintenance.dto.ServiceRecordDTO;
import com.example.maintenance.service.ServiceRecordService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api")
public class ServiceRecordController {

    private final ServiceRecordService recordService;

    public ServiceRecordController(ServiceRecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping("/cars/{carId}/service-history")
    public ResponseEntity<Page<ServiceRecordDTO>> getHistory(
            @PathVariable Long carId,
            @PageableDefault(size = 10, sort = "dateOfService", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(recordService.getHistory(carId, pageable));
    }

    @PostMapping("/service-records")
    public ResponseEntity<ServiceRecordDTO> create(@Valid @RequestBody ServiceRecordDTO dto) {
        ServiceRecordDTO created = recordService.create(dto);
        return ResponseEntity.created(URI.create("/api/service-records/" + created.getId()))
                .body(created);
    }

    @DeleteMapping("/cars/{carId}/service-records/{recordId}")
    public ResponseEntity<Void> delete(@PathVariable Long carId,
                                       @PathVariable Long recordId) {
        recordService.delete(carId, recordId);
        return ResponseEntity.noContent().build();
    }
}

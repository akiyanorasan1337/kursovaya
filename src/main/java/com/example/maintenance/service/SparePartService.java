package com.example.maintenance.service;

import com.example.maintenance.converter.SparePartConverter;
import com.example.maintenance.dto.SparePartDTO;
import com.example.maintenance.entity.SparePart;
import com.example.maintenance.entity.User;
import com.example.maintenance.exception.ResourceNotFoundException;
import com.example.maintenance.repository.SparePartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// CRUD по шаблонам запчастей (car = null).
@Service
public class SparePartService {

    private final SparePartRepository repository;
    private final SparePartConverter converter;
    private final CurrentUserService currentUserService;

    public SparePartService(SparePartRepository repository,
                            SparePartConverter converter,
                            CurrentUserService currentUserService) {
        this.repository = repository;
        this.converter = converter;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<SparePartDTO> getAll() {
        Long userId = currentUserService.getCurrentUserId();
        return repository.findTemplatesByOwnerId(userId)
                .stream().map(converter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SparePartDTO getById(Long id) {
        return converter.toDto(findOwnedTemplate(id));
    }

    @Transactional
    public SparePartDTO create(SparePartDTO dto) {
        User owner = currentUserService.getCurrentUser();
        SparePart entity = converter.toEntity(dto);
        entity.setId(null);
        entity.setOwner(owner);
        entity.setCar(null);
        return converter.toDto(repository.save(entity));
    }

    @Transactional
    public SparePartDTO update(Long id, SparePartDTO dto) {
        SparePart p = findOwnedTemplate(id);
        converter.updateEntity(p, dto);
        return converter.toDto(repository.save(p));
    }

    @Transactional
    public void delete(Long id) {
        SparePart p = findOwnedTemplate(id);
        repository.delete(p);
    }

    private SparePart findOwnedTemplate(Long id) {
        Long userId = currentUserService.getCurrentUserId();
        return repository.findTemplateByIdAndOwnerId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("sparePart.notFound"));
    }
}

package com.example.maintenance.service;

import com.example.maintenance.converter.MaintenanceRuleConverter;
import com.example.maintenance.dto.MaintenanceRuleDTO;
import com.example.maintenance.entity.MaintenanceRule;
import com.example.maintenance.entity.SparePart;
import com.example.maintenance.entity.User;
import com.example.maintenance.exception.ResourceNotFoundException;
import com.example.maintenance.exception.ValidationException;
import com.example.maintenance.repository.MaintenanceRuleRepository;
import com.example.maintenance.repository.SparePartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// CRUD по шаблонам регламентов (car = null).
@Service
public class MaintenanceRuleService {

    private final MaintenanceRuleRepository ruleRepository;
    private final SparePartRepository sparePartRepository;
    private final MaintenanceRuleConverter converter;
    private final CurrentUserService currentUserService;

    public MaintenanceRuleService(MaintenanceRuleRepository ruleRepository,
                                  SparePartRepository sparePartRepository,
                                  MaintenanceRuleConverter converter,
                                  CurrentUserService currentUserService) {
        this.ruleRepository = ruleRepository;
        this.sparePartRepository = sparePartRepository;
        this.converter = converter;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRuleDTO> getAll() {
        Long userId = currentUserService.getCurrentUserId();
        return ruleRepository.findTemplatesByOwnerIdWithSpareParts(userId).stream()
                .map(converter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public MaintenanceRuleDTO getById(Long id) {
        Long userId = currentUserService.getCurrentUserId();
        MaintenanceRule rule = ruleRepository
                .findTemplateByIdAndOwnerIdWithSpareParts(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("rule.notFound"));
        return converter.toDto(rule);
    }

    @Transactional
    public MaintenanceRuleDTO create(MaintenanceRuleDTO dto) {
        User owner = currentUserService.getCurrentUser();

        if (ruleRepository.existsTemplate(owner.getId(), dto.getName())) {
            throw new ValidationException("rule.name.duplicate");
        }

        MaintenanceRule rule = converter.toEntity(dto);
        rule.setId(null);
        rule.setOwner(owner);
        rule.setCar(null);
        attachTemplateSpareParts(rule, owner.getId(), dto.getSparePartIds());
        return converter.toDto(ruleRepository.save(rule));
    }

    @Transactional
    public MaintenanceRuleDTO update(Long id, MaintenanceRuleDTO dto) {
        Long userId = currentUserService.getCurrentUserId();
        MaintenanceRule rule = ruleRepository
                .findTemplateByIdAndOwnerIdWithSpareParts(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("rule.notFound"));

        if (dto.getName() != null && !dto.getName().equals(rule.getName())
                && ruleRepository.existsTemplate(userId, dto.getName())) {
            throw new ValidationException("rule.name.duplicate");
        }

        converter.updateEntity(rule, dto);
        if (dto.getSparePartIds() != null) {
            attachTemplateSpareParts(rule, userId, dto.getSparePartIds());
        }
        return converter.toDto(ruleRepository.save(rule));
    }

    @Transactional
    public void delete(Long id) {
        Long userId = currentUserService.getCurrentUserId();
        MaintenanceRule rule = ruleRepository
                .findTemplateByIdAndOwnerIdWithSpareParts(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("rule.notFound"));
        ruleRepository.delete(rule);
    }

    private void attachTemplateSpareParts(MaintenanceRule rule, Long ownerId, Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            rule.setSpareParts(new HashSet<>());
            return;
        }
        List<SparePart> parts = sparePartRepository.findTemplatesByOwnerIdAndIdIn(ownerId, ids);
        rule.setSpareParts(new HashSet<>(parts));
    }
}

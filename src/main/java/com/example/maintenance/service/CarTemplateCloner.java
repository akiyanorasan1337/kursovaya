package com.example.maintenance.service;

import com.example.maintenance.entity.Car;
import com.example.maintenance.entity.MaintenanceRule;
import com.example.maintenance.entity.SparePart;
import com.example.maintenance.entity.User;
import com.example.maintenance.repository.MaintenanceRuleRepository;
import com.example.maintenance.repository.SparePartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Клонирует шаблоны пользователя (car = null) в копии, привязанные к новой машине.
@Service
public class CarTemplateCloner {

    private final SparePartRepository sparePartRepository;
    private final MaintenanceRuleRepository ruleRepository;

    public CarTemplateCloner(SparePartRepository sparePartRepository,
                             MaintenanceRuleRepository ruleRepository) {
        this.sparePartRepository = sparePartRepository;
        this.ruleRepository = ruleRepository;
    }

    @Transactional
    public void cloneTemplatesIntoCar(User owner, Car car) {
        List<SparePart> partTemplates = sparePartRepository.findTemplatesByOwnerId(owner.getId());
        Map<Long, SparePart> tplPartIdToCopy = new HashMap<>();
        for (SparePart tpl : partTemplates) {
            SparePart copy = SparePart.builder()
                    .owner(owner)
                    .car(car)
                    .name(tpl.getName())
                    .description(tpl.getDescription())
                    .price(tpl.getPrice())
                    .build();
            copy = sparePartRepository.save(copy);
            tplPartIdToCopy.put(tpl.getId(), copy);
        }

        List<MaintenanceRule> ruleTemplates =
                ruleRepository.findTemplatesByOwnerIdWithSpareParts(owner.getId());
        for (MaintenanceRule tpl : ruleTemplates) {
            Set<SparePart> linked = new HashSet<>();
            for (SparePart tplPart : tpl.getSpareParts()) {
                SparePart copy = tplPartIdToCopy.get(tplPart.getId());
                if (copy != null) linked.add(copy);
            }
            MaintenanceRule copy = MaintenanceRule.builder()
                    .owner(owner)
                    .car(car)
                    .name(tpl.getName())
                    .description(tpl.getDescription())
                    .mileageIntervalKm(tpl.getMileageIntervalKm())
                    .timeIntervalMonths(tpl.getTimeIntervalMonths())
                    .spareParts(linked)
                    .build();
            ruleRepository.save(copy);
        }
    }
}

package com.example.maintenance.service;

import com.example.maintenance.entity.MaintenanceRule;
import com.example.maintenance.entity.SparePart;
import com.example.maintenance.entity.User;
import com.example.maintenance.repository.MaintenanceRuleRepository;
import com.example.maintenance.repository.SparePartRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

// Заводские шаблоны регламентов и запчастей (car = null) для нового пользователя.
@Component
public class DefaultDataProvider {

    private final SparePartRepository sparePartRepository;
    private final MaintenanceRuleRepository ruleRepository;

    public DefaultDataProvider(SparePartRepository sparePartRepository,
                               MaintenanceRuleRepository ruleRepository) {
        this.sparePartRepository = sparePartRepository;
        this.ruleRepository = ruleRepository;
    }

    private record PartTpl(String name, String description, String price) {}
    private record RuleTpl(String name, String description,
                           int mileageKm, int months, List<String> partNames) {}

    private static final List<PartTpl> PART_TEMPLATES = List.of(
            new PartTpl("Моторное масло 5W-40 (4л)", "Синтетическое масло для замены при ТО", "2800.00"),
            new PartTpl("Масляный фильтр", "Стандартный фильтр для замены масла", "650.00"),
            new PartTpl("Воздушный фильтр", "Фильтр воздухозаборника двигателя", "800.00"),
            new PartTpl("Салонный фильтр", "Угольный фильтр салона", "1100.00"),
            new PartTpl("Топливный фильтр", "Бензиновый фильтр", "1400.00"),
            new PartTpl("Свечи зажигания (комплект 4 шт.)", "Иридиевые свечи", "3200.00"),
            new PartTpl("Тормозные колодки (комплект)", "Передние тормозные колодки", "4500.00"),
            new PartTpl("Антифриз (5л)", "Концентрат G12+", "1900.00"),
            new PartTpl("Ремень ГРМ + ролики", "Комплект замены ГРМ", "8500.00")
    );

    private static final List<RuleTpl> RULE_TEMPLATES = List.of(
            new RuleTpl("Замена моторного масла", "Замена масла и масляного фильтра",
                    10000, 12, List.of("Моторное масло 5W-40 (4л)", "Масляный фильтр")),
            new RuleTpl("Замена воздушного фильтра", "Чистка / замена воздушного фильтра",
                    20000, 12, List.of("Воздушный фильтр")),
            new RuleTpl("Замена салонного фильтра", "Замена фильтра салона",
                    15000, 12, List.of("Салонный фильтр")),
            new RuleTpl("Замена топливного фильтра", "Замена топливного фильтра",
                    30000, 24, List.of("Топливный фильтр")),
            new RuleTpl("Замена свечей зажигания", "Замена свечей",
                    30000, 36, List.of("Свечи зажигания (комплект 4 шт.)")),
            new RuleTpl("Замена тормозных колодок", "Передние колодки",
                    40000, 24, List.of("Тормозные колодки (комплект)")),
            new RuleTpl("Замена антифриза", "Полная замена охлаждающей жидкости",
                    60000, 36, List.of("Антифриз (5л)")),
            new RuleTpl("Замена ремня ГРМ", "Замена ремня ГРМ с роликами",
                    90000, 60, List.of("Ремень ГРМ + ролики"))
    );

    @Transactional
    public void seedTemplatesFor(User user) {
        Map<String, SparePart> partsByName = new HashMap<>();
        for (PartTpl pt : PART_TEMPLATES) {
            SparePart p = SparePart.builder()
                    .owner(user)
                    .car(null)
                    .name(pt.name())
                    .description(pt.description())
                    .price(new BigDecimal(pt.price()))
                    .build();
            p = sparePartRepository.save(p);
            partsByName.put(pt.name(), p);
        }

        for (RuleTpl rt : RULE_TEMPLATES) {
            if (ruleRepository.existsTemplate(user.getId(), rt.name())) continue;
            Set<SparePart> linked = new HashSet<>();
            for (String n : rt.partNames()) {
                SparePart sp = partsByName.get(n);
                if (sp != null) linked.add(sp);
            }
            MaintenanceRule r = MaintenanceRule.builder()
                    .owner(user)
                    .car(null)
                    .name(rt.name())
                    .description(rt.description())
                    .mileageIntervalKm(rt.mileageKm())
                    .timeIntervalMonths(rt.months())
                    .spareParts(linked)
                    .build();
            ruleRepository.save(r);
        }
    }
}

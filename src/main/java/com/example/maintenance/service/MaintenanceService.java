package com.example.maintenance.service;

import com.example.maintenance.converter.SparePartConverter;
import com.example.maintenance.dto.UpcomingMaintenanceDTO;
import com.example.maintenance.entity.Car;
import com.example.maintenance.entity.MaintenanceRule;
import com.example.maintenance.entity.ServiceRecord;
import com.example.maintenance.repository.MaintenanceRuleRepository;
import com.example.maintenance.repository.ServiceRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Расчёт предстоящих ТО для конкретной машины с учётом пробега, времени и истории.
@Service
public class MaintenanceService {

    private static final int URGENT_KM_THRESHOLD = 500;
    private static final int URGENT_DAYS_THRESHOLD = 14;
    private static final int UPCOMING_KM_THRESHOLD = 2000;
    private static final int UPCOMING_DAYS_THRESHOLD = 60;

    private final CarService carService;
    private final MaintenanceRuleRepository ruleRepository;
    private final ServiceRecordRepository recordRepository;
    private final SparePartConverter sparePartConverter;

    public MaintenanceService(CarService carService,
                              MaintenanceRuleRepository ruleRepository,
                              ServiceRecordRepository recordRepository,
                              SparePartConverter sparePartConverter) {
        this.carService = carService;
        this.ruleRepository = ruleRepository;
        this.recordRepository = recordRepository;
        this.sparePartConverter = sparePartConverter;
    }

    @Transactional(readOnly = true)
    public List<UpcomingMaintenanceDTO> getUpcomingMaintenance(Long carId) {
        Car car = carService.findOwnedCar(carId);
        List<MaintenanceRule> rules = ruleRepository.findAllByCarIdWithSpareParts(car.getId());
        LocalDate today = LocalDate.now();

        return rules.stream()
                .map(rule -> buildForRule(car, rule, today))
                .sorted(Comparator
                        .comparingInt(UpcomingMaintenanceDTO::getStatusOrder)
                        .thenComparing(d -> d.getKmRemaining() == null
                                ? Integer.MAX_VALUE : d.getKmRemaining()))
                .toList();
    }

    private UpcomingMaintenanceDTO buildForRule(Car car, MaintenanceRule rule, LocalDate today) {
        Optional<ServiceRecord> lastOpt =
                recordRepository.findLatestByCarAndRule(car.getId(), rule.getId());

        Integer baselineMileage;
        LocalDate baselineDate;
        LocalDate lastDate = null;
        Integer lastMileage = null;

        if (lastOpt.isPresent()) {
            ServiceRecord last = lastOpt.get();
            baselineMileage = last.getMileageAtService();
            baselineDate = last.getDateOfService();
            lastDate = last.getDateOfService();
            lastMileage = last.getMileageAtService();
        } else {
            baselineMileage = car.getCurrentMileage();
            baselineDate = today;
        }

        int dueAtMileage = baselineMileage + rule.getMileageIntervalKm();
        LocalDate dueAtDate = baselineDate.plusMonths(rule.getTimeIntervalMonths());

        int kmRemaining = dueAtMileage - car.getCurrentMileage();
        long daysRemaining = ChronoUnit.DAYS.between(today, dueAtDate);

        UpcomingMaintenanceDTO.Status status = computeStatus(kmRemaining, daysRemaining);

        BigDecimal estimatedCost = rule.getSpareParts().stream()
                .map(p -> p.getPrice() == null ? BigDecimal.ZERO : p.getPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return UpcomingMaintenanceDTO.builder()
                .ruleId(rule.getId())
                .ruleName(rule.getName())
                .ruleDescription(rule.getDescription())
                .mileageIntervalKm(rule.getMileageIntervalKm())
                .timeIntervalMonths(rule.getTimeIntervalMonths())
                .dueAtMileage(dueAtMileage)
                .dueAtDate(dueAtDate)
                .kmRemaining(kmRemaining)
                .daysRemaining(daysRemaining)
                .lastServiceDate(lastDate)
                .lastServiceMileage(lastMileage)
                .estimatedCost(estimatedCost)
                .spareParts(rule.getSpareParts().stream()
                        .map(sparePartConverter::toDto)
                        .toList())
                .status(status)
                .build();
    }

    private UpcomingMaintenanceDTO.Status computeStatus(int kmRemaining, long daysRemaining) {
        if (kmRemaining < 0 || daysRemaining < 0) {
            return UpcomingMaintenanceDTO.Status.OVERDUE;
        }
        if (kmRemaining <= URGENT_KM_THRESHOLD || daysRemaining <= URGENT_DAYS_THRESHOLD) {
            return UpcomingMaintenanceDTO.Status.URGENT;
        }
        if (kmRemaining <= UPCOMING_KM_THRESHOLD || daysRemaining <= UPCOMING_DAYS_THRESHOLD) {
            return UpcomingMaintenanceDTO.Status.UPCOMING;
        }
        return UpcomingMaintenanceDTO.Status.OK;
    }
}

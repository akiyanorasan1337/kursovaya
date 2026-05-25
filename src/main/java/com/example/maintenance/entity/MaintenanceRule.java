package com.example.maintenance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "maintenance_rules",
        indexes = {
                @Index(name = "idx_rule_owner_car", columnList = "owner_id, car_id"),
                @Index(name = "idx_rule_car",      columnList = "car_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaintenanceRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_rule_owner"))
    private User owner;

    // null = шаблон пользователя, иначе = регламент конкретной машины
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id",
            foreignKey = @ForeignKey(name = "fk_rule_car"))
    private Car car;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "mileage_interval_km", nullable = false)
    private Integer mileageIntervalKm;

    @Column(name = "time_interval_months", nullable = false)
    private Integer timeIntervalMonths;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "maintenance_rule_spare_parts",
            joinColumns = @JoinColumn(name = "rule_id",
                    foreignKey = @ForeignKey(name = "fk_mrsp_rule")),
            inverseJoinColumns = @JoinColumn(name = "spare_part_id",
                    foreignKey = @ForeignKey(name = "fk_mrsp_part"))
    )
    @Builder.Default
    private Set<SparePart> spareParts = new HashSet<>();
}

package com.example.maintenance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "spare_parts",
        indexes = {
                @Index(name = "idx_part_owner_car", columnList = "owner_id, car_id"),
                @Index(name = "idx_part_car",       columnList = "car_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SparePart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_part_owner"))
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id",
            foreignKey = @ForeignKey(name = "fk_part_car"))
    private Car car;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToMany(mappedBy = "spareParts", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<MaintenanceRule> maintenanceRules = new HashSet<>();
}

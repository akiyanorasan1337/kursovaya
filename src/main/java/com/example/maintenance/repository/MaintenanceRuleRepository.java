package com.example.maintenance.repository;

import com.example.maintenance.entity.MaintenanceRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceRuleRepository extends JpaRepository<MaintenanceRule, Long> {

    @Query("SELECT DISTINCT r FROM MaintenanceRule r " +
            "LEFT JOIN FETCH r.spareParts " +
            "WHERE r.owner.id = :ownerId AND r.car IS NULL")
    List<MaintenanceRule> findTemplatesByOwnerIdWithSpareParts(@Param("ownerId") Long ownerId);

    @Query("SELECT r FROM MaintenanceRule r " +
            "LEFT JOIN FETCH r.spareParts " +
            "WHERE r.id = :id AND r.owner.id = :ownerId AND r.car IS NULL")
    Optional<MaintenanceRule> findTemplateByIdAndOwnerIdWithSpareParts(
            @Param("id") Long id, @Param("ownerId") Long ownerId);

    @Query("SELECT COUNT(r) > 0 FROM MaintenanceRule r " +
            "WHERE r.owner.id = :ownerId AND r.car IS NULL AND r.name = :name")
    boolean existsTemplate(@Param("ownerId") Long ownerId, @Param("name") String name);

    @Query("SELECT DISTINCT r FROM MaintenanceRule r " +
            "LEFT JOIN FETCH r.spareParts " +
            "WHERE r.car.id = :carId")
    List<MaintenanceRule> findAllByCarIdWithSpareParts(@Param("carId") Long carId);

    @Query("SELECT r FROM MaintenanceRule r " +
            "LEFT JOIN FETCH r.spareParts " +
            "WHERE r.id = :id AND r.car.id = :carId")
    Optional<MaintenanceRule> findByIdAndCarIdWithSpareParts(
            @Param("id") Long id, @Param("carId") Long carId);

    @Query("SELECT COUNT(r) > 0 FROM MaintenanceRule r " +
            "WHERE r.car.id = :carId AND r.name = :name")
    boolean existsByCarIdAndName(@Param("carId") Long carId, @Param("name") String name);

    List<MaintenanceRule> findByCarId(Long carId);
}

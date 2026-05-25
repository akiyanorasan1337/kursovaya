package com.example.maintenance.repository;

import com.example.maintenance.entity.ServiceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRecordRepository extends JpaRepository<ServiceRecord, Long> {

    @Query("SELECT r FROM ServiceRecord r WHERE r.car.id = :carId")
    Page<ServiceRecord> findByCarId(@Param("carId") Long carId, Pageable pageable);

    @Query("SELECT r FROM ServiceRecord r " +
            "WHERE r.car.id = :carId AND r.maintenanceRule.id = :ruleId " +
            "ORDER BY r.dateOfService DESC, r.mileageAtService DESC")
    List<ServiceRecord> findLatestByCarAndRule(@Param("carId") Long carId,
                                               @Param("ruleId") Long ruleId,
                                               Pageable pageable);

    default Optional<ServiceRecord> findLatestByCarAndRule(Long carId, Long ruleId) {
        List<ServiceRecord> list = findLatestByCarAndRule(carId, ruleId,
                org.springframework.data.domain.PageRequest.of(0, 1));
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    List<ServiceRecord> findByCarId(Long carId);

    Optional<ServiceRecord> findByIdAndCarId(Long id, Long carId);
}

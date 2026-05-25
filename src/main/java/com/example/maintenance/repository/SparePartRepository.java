package com.example.maintenance.repository;

import com.example.maintenance.entity.SparePart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface SparePartRepository extends JpaRepository<SparePart, Long> {

    @Query("SELECT s FROM SparePart s " +
            "WHERE s.owner.id = :ownerId AND s.car IS NULL " +
            "ORDER BY s.name ASC")
    List<SparePart> findTemplatesByOwnerId(@Param("ownerId") Long ownerId);

    @Query("SELECT s FROM SparePart s " +
            "WHERE s.id = :id AND s.owner.id = :ownerId AND s.car IS NULL")
    Optional<SparePart> findTemplateByIdAndOwnerId(
            @Param("id") Long id, @Param("ownerId") Long ownerId);

    @Query("SELECT s FROM SparePart s " +
            "WHERE s.owner.id = :ownerId AND s.car IS NULL AND s.id IN :ids")
    List<SparePart> findTemplatesByOwnerIdAndIdIn(
            @Param("ownerId") Long ownerId, @Param("ids") Set<Long> ids);

    @Query("SELECT s FROM SparePart s " +
            "WHERE s.car.id = :carId ORDER BY s.name ASC")
    List<SparePart> findAllByCarId(@Param("carId") Long carId);

    @Query("SELECT s FROM SparePart s " +
            "WHERE s.id = :id AND s.car.id = :carId")
    Optional<SparePart> findByIdAndCarId(
            @Param("id") Long id, @Param("carId") Long carId);

    @Query("SELECT s FROM SparePart s " +
            "WHERE s.car.id = :carId AND s.id IN :ids")
    List<SparePart> findByCarIdAndIdIn(
            @Param("carId") Long carId, @Param("ids") Set<Long> ids);

    List<SparePart> findByCarId(Long carId);
}

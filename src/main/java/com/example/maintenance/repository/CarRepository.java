package com.example.maintenance.repository;

import com.example.maintenance.entity.Car;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    List<Car> findByOwnerId(Long ownerId, Sort sort);

    List<Car> findByOwnerId(Long ownerId);

    Optional<Car> findByIdAndOwnerId(Long id, Long ownerId);

    @Query("SELECT c FROM Car c WHERE c.owner.id = :ownerId AND " +
            "LOWER(c.brand) LIKE LOWER(CONCAT('%', :brand, '%'))")
    List<Car> findByOwnerIdAndBrand(@Param("ownerId") Long ownerId,
                                    @Param("brand") String brand);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.owner.id = :ownerId")
    long countByOwnerId(@Param("ownerId") Long ownerId);
}

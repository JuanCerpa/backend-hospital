package com.backend.hospital.repository;


import com.backend.hospital.model.Medicine;
import com.backend.hospital.model.enums.MedicineCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findByName(String name);
    List<Medicine> findByCategory(MedicineCategory category);
    List<Medicine> findByActiveTrue();
    Page<Medicine> findByActiveTrue(Pageable pageable);

    @Query("SELECT m FROM Medicine m WHERE m.active = true AND (LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(m.genericName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Medicine> searchActiveMedicines(@Param("search") String search, Pageable pageable);

    @Query("SELECT m FROM Medicine m WHERE m.stock <= m.minStock AND m.active = true")
    List<Medicine> findLowStockMedicines();

    @Query("SELECT COUNT(m) FROM Medicine m WHERE m.active = true")
    Long countActiveMedicines();

    @Query("SELECT m FROM Medicine m WHERE m.stock = 0 AND m.active = true")
    List<Medicine> findOutOfStockMedicines();
}
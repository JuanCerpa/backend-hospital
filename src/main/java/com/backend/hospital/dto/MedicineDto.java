package com.backend.hospital.dto;

import com.backend.hospital.model.enums.MedicineCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicineDto {
    private Long id;
    private String name;
    private String genericName;
    private String description;
    private MedicineCategory category;
    private String manufacturer;
    private Integer stock;
    private Integer minStock;
    private BigDecimal price;
    private LocalDate expirationDate;
    private Boolean requiresPrescription;
    private String sideEffects;
    private String dosageInstructions;
    private Boolean active;
    private LocalDateTime createdAt;
}
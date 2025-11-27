package com.backend.hospital.dto;

import com.backend.hospital.model.enums.MedicineCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateMedicineRequest {
    @NotBlank
    private String name;

    private String genericName;
    private String description;
    private MedicineCategory category;
    private String manufacturer;

    @NotNull
    private Integer stock;

    @NotNull
    private Integer minStock;

    @NotNull
    private BigDecimal price;

    private LocalDate expirationDate;
    private Boolean requiresPrescription;
    private String sideEffects;
    private String dosageInstructions;
}
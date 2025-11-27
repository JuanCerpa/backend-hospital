package com.backend.hospital.controller;

import com.backend.hospital.dto.*;
import com.backend.hospital.model.enums.MedicineCategory;
import com.backend.hospital.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @PostMapping
    public ResponseEntity<ApiResponse<MedicineDto>> createMedicine(@Valid @RequestBody CreateMedicineRequest request) {
        MedicineDto medicineDto = medicineService.createMedicine(request);
        return ResponseEntity.ok(ApiResponse.success(medicineDto, "Medicamento creado exitosamente"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PaginatedResponse<MedicineDto>>> getAllMedicines(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<MedicineDto> medicinesPage = medicineService.getMedicines(pageable);

        PaginatedResponse<MedicineDto> response = new PaginatedResponse<>(
                medicinesPage.getContent(),
                medicinesPage.getNumber(),
                medicinesPage.getTotalPages(),
                medicinesPage.getTotalElements(),
                medicinesPage.getSize(),
                medicinesPage.isFirst(),
                medicinesPage.isLast()
        );

        return ResponseEntity.ok(ApiResponse.success(response, "Medicamentos obtenidos exitosamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicineDto>> getMedicineById(@PathVariable Long id) {
        MedicineDto medicineDto = medicineService.getMedicineById(id);
        return ResponseEntity.ok(ApiResponse.success(medicineDto, "Medicamento obtenido exitosamente"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicineDto>> updateMedicine(
            @PathVariable Long id,
            @Valid @RequestBody CreateMedicineRequest request) {

        MedicineDto medicineDto = medicineService.updateMedicine(id, request);
        return ResponseEntity.ok(ApiResponse.success(medicineDto, "Medicamento actualizado exitosamente"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PaginatedResponse<MedicineDto>>> searchMedicines(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<MedicineDto> medicinesPage = medicineService.searchMedicines(query, pageable);

        PaginatedResponse<MedicineDto> response = new PaginatedResponse<>(
                medicinesPage.getContent(),
                medicinesPage.getNumber(),
                medicinesPage.getTotalPages(),
                medicinesPage.getTotalElements(),
                medicinesPage.getSize(),
                medicinesPage.isFirst(),
                medicinesPage.isLast()
        );

        return ResponseEntity.ok(ApiResponse.success(response, "Búsqueda completada exitosamente"));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<MedicineDto>>> getMedicinesByCategory(@PathVariable MedicineCategory category) {
        List<MedicineDto> medicines = medicineService.getMedicinesByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(medicines, "Medicamentos por categoría obtenidos exitosamente"));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<MedicineDto>>> getLowStockMedicines() {
        List<MedicineDto> medicines = medicineService.getLowStockMedicines();
        return ResponseEntity.ok(ApiResponse.success(medicines, "Medicamentos con stock bajo obtenidos exitosamente"));
    }

    @GetMapping("/out-of-stock")
    public ResponseEntity<ApiResponse<List<MedicineDto>>> getOutOfStockMedicines() {
        List<MedicineDto> medicines = medicineService.getOutOfStockMedicines();
        return ResponseEntity.ok(ApiResponse.success(medicines, "Medicamentos agotados obtenidos exitosamente"));
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<String>> updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {

        medicineService.updateStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.success(null, "Stock actualizado exitosamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Medicamento eliminado exitosamente"));
    }
}
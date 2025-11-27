package com.backend.hospital.controller;

import com.backend.hospital.dto.ApiResponse;
import com.backend.hospital.dto.MedicineDto;
import com.backend.hospital.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping("/medicines")
    public ResponseEntity<ApiResponse<List<MedicineDto>>> getAllMedicines() {
        List<MedicineDto> medicines = medicineService.getAllMedicines();
        return ResponseEntity.ok(ApiResponse.success(medicines, "Inventario de medicamentos obtenido exitosamente"));
    }

    @GetMapping("/stock")
    public ResponseEntity<ApiResponse<List<MedicineDto>>> getStockStatus() {
        List<MedicineDto> medicines = medicineService.getAllMedicines();
        return ResponseEntity.ok(ApiResponse.success(medicines, "Estado de stock obtenido exitosamente"));
    }

    @GetMapping("/stock-alert")
    public ResponseEntity<ApiResponse<List<MedicineDto>>> getStockAlerts() {
        List<MedicineDto> lowStock = medicineService.getLowStockMedicines();
        List<MedicineDto> outOfStock = medicineService.getOutOfStockMedicines();

        lowStock.addAll(outOfStock);

        return ResponseEntity.ok(ApiResponse.success(lowStock, "Alertas de stock obtenidas exitosamente"));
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

    @PutMapping("/medicines/{id}/stock")
    public ResponseEntity<ApiResponse<String>> updateMedicineStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {

        medicineService.updateStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.success(null, "Stock de medicamento actualizado exitosamente"));
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getInventoryStatistics() {
        Long totalMedicines = medicineService.getTotalMedicines();
        Long lowStockCount = (long) medicineService.getLowStockMedicines().size();
        Long outOfStockCount = (long) medicineService.getOutOfStockMedicines().size();

        Map<String, Long> statistics = new HashMap<>();
        statistics.put("totalMedicines", totalMedicines);
        statistics.put("lowStockCount", lowStockCount);
        statistics.put("outOfStockCount", outOfStockCount);

        return ResponseEntity.ok(ApiResponse.success(statistics, "Estadísticas de inventario obtenidas exitosamente"));
    }
}
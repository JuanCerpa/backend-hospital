package com.backend.hospital.service;

import com.backend.hospital.dto.MedicineDto;
import com.backend.hospital.dto.CreateMedicineRequest;
import com.backend.hospital.model.Medicine;
import com.backend.hospital.model.enums.MedicineCategory;
import com.backend.hospital.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    public MedicineDto createMedicine(CreateMedicineRequest request) {
        if (medicineRepository.findByName(request.getName()).isPresent()) {
            throw new RuntimeException("Ya existe un medicamento con ese nombre");
        }

        Medicine medicine = new Medicine();
        medicine.setName(request.getName());
        medicine.setGenericName(request.getGenericName());
        medicine.setDescription(request.getDescription());
        medicine.setCategory(request.getCategory());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setStock(request.getStock());
        medicine.setMinStock(request.getMinStock());
        medicine.setPrice(request.getPrice());
        medicine.setExpirationDate(request.getExpirationDate());
        medicine.setRequiresPrescription(request.getRequiresPrescription());
        medicine.setSideEffects(request.getSideEffects());
        medicine.setDosageInstructions(request.getDosageInstructions());
        medicine.setActive(true);
        medicine.setCreatedAt(LocalDateTime.now());

        Medicine savedMedicine = medicineRepository.save(medicine);
        return convertToDto(savedMedicine);
    }

    public MedicineDto updateMedicine(Long id, CreateMedicineRequest request) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicamento no encontrado"));

        medicine.setName(request.getName());
        medicine.setGenericName(request.getGenericName());
        medicine.setDescription(request.getDescription());
        medicine.setCategory(request.getCategory());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setStock(request.getStock());
        medicine.setMinStock(request.getMinStock());
        medicine.setPrice(request.getPrice());
        medicine.setExpirationDate(request.getExpirationDate());
        medicine.setRequiresPrescription(request.getRequiresPrescription());
        medicine.setSideEffects(request.getSideEffects());
        medicine.setDosageInstructions(request.getDosageInstructions());

        Medicine updatedMedicine = medicineRepository.save(medicine);
        return convertToDto(updatedMedicine);
    }

    public MedicineDto getMedicineById(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicamento no encontrado"));
        return convertToDto(medicine);
    }

    public List<MedicineDto> getAllMedicines() {
        return medicineRepository.findByActiveTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Page<MedicineDto> getMedicines(Pageable pageable) {
        return medicineRepository.findByActiveTrue(pageable)
                .map(this::convertToDto);
    }

    public Page<MedicineDto> searchMedicines(String search, Pageable pageable) {
        return medicineRepository.searchActiveMedicines(search, pageable)
                .map(this::convertToDto);
    }

    public List<MedicineDto> getMedicinesByCategory(MedicineCategory category) {
        return medicineRepository.findByCategory(category).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<MedicineDto> getLowStockMedicines() {
        return medicineRepository.findLowStockMedicines().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<MedicineDto> getOutOfStockMedicines() {
        return medicineRepository.findOutOfStockMedicines().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public void deleteMedicine(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicamento no encontrado"));
        medicine.setActive(false);
        medicineRepository.save(medicine);
    }

    public void updateStock(Long id, Integer quantity) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicamento no encontrado"));

        int newStock = medicine.getStock() + quantity;
        if (newStock < 0) {
            throw new RuntimeException("Stock no puede ser negativo");
        }

        medicine.setStock(newStock);
        medicineRepository.save(medicine);
    }

    public Long getTotalMedicines() {
        return medicineRepository.countActiveMedicines();
    }

    private MedicineDto convertToDto(Medicine medicine) {
        return new MedicineDto(
                medicine.getId(),
                medicine.getName(),
                medicine.getGenericName(),
                medicine.getDescription(),
                medicine.getCategory(),
                medicine.getManufacturer(),
                medicine.getStock(),
                medicine.getMinStock(),
                medicine.getPrice(),
                medicine.getExpirationDate(),
                medicine.getRequiresPrescription(),
                medicine.getSideEffects(),
                medicine.getDosageInstructions(),
                medicine.getActive(),
                medicine.getCreatedAt()
        );
    }
}
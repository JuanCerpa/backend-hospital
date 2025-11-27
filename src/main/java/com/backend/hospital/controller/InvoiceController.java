package com.backend.hospital.controller;

import com.backend.hospital.dto.*;
import com.backend.hospital.model.enums.InvoiceStatus;
import com.backend.hospital.model.enums.PaymentMethod;
import com.backend.hospital.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @PostMapping
    public ResponseEntity<ApiResponse<InvoiceDto>> createInvoice(@Valid @RequestBody CreateInvoiceRequest request) {
        InvoiceDto invoiceDto = invoiceService.createInvoice(request);
        return ResponseEntity.ok(ApiResponse.success(invoiceDto, "Factura creada exitosamente"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PaginatedResponse<InvoiceDto>>> getAllInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<InvoiceDto> invoicesPage = invoiceService.getAllInvoices(pageable);

        PaginatedResponse<InvoiceDto> response = new PaginatedResponse<>(
                invoicesPage.getContent(),
                invoicesPage.getNumber(),
                invoicesPage.getTotalPages(),
                invoicesPage.getTotalElements(),
                invoicesPage.getSize(),
                invoicesPage.isFirst(),
                invoicesPage.isLast()
        );

        return ResponseEntity.ok(ApiResponse.success(response, "Facturas obtenidas exitosamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InvoiceDto>> getInvoiceById(@PathVariable Long id) {
        InvoiceDto invoiceDto = invoiceService.getInvoiceById(id);
        return ResponseEntity.ok(ApiResponse.success(invoiceDto, "Factura obtenida exitosamente"));
    }

    @GetMapping("/number/{invoiceNumber}")
    public ResponseEntity<ApiResponse<InvoiceDto>> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        InvoiceDto invoiceDto = invoiceService.getInvoiceByNumber(invoiceNumber);
        return ResponseEntity.ok(ApiResponse.success(invoiceDto, "Factura obtenida exitosamente"));
    }

    @GetMapping("/my-invoices")
    public ResponseEntity<ApiResponse<List<InvoiceDto>>> getPatientInvoices(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        List<InvoiceDto> invoices = invoiceService.getPatientInvoices(userEmail);
        return ResponseEntity.ok(ApiResponse.success(invoices, "Mis facturas obtenidas exitosamente"));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<InvoiceDto>>> getInvoicesByStatus(@PathVariable InvoiceStatus status) {
        List<InvoiceDto> invoices = invoiceService.getInvoicesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(invoices, "Facturas por estado obtenidas exitosamente"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<InvoiceDto>> updateInvoiceStatus(
            @PathVariable Long id,
            @RequestParam InvoiceStatus status,
            @RequestParam(required = false) PaymentMethod paymentMethod) {

        InvoiceDto invoiceDto = invoiceService.updateInvoiceStatus(id, status, paymentMethod);
        return ResponseEntity.ok(ApiResponse.success(invoiceDto, "Estado de factura actualizado exitosamente"));
    }

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<Double>> getTotalRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        Double revenue = invoiceService.getTotalRevenue(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(revenue, "Ingresos totales obtenidos exitosamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Factura eliminada exitosamente"));
    }

    private String extractEmailFromToken(String token) {
        return "patient@hospital.com"; // Placeholder
    }
}
package com.backend.hospital.dto;


import com.backend.hospital.model.enums.InvoiceStatus;
import com.backend.hospital.model.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDto {
    private Long id;
    private String invoiceNumber;
    private PatientDto patient;
    private AppointmentDto appointment;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private InvoiceStatus status;
    private PaymentMethod paymentMethod;
    private BigDecimal insuranceCoverage;
    private BigDecimal patientPortion;
    private List<InvoiceItemDto> items;
    private LocalDateTime createdAt;
}
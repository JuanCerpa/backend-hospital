package com.backend.hospital.dto;

import com.backend.hospital.model.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateInvoiceRequest {
    private Long appointmentId;
    private List<InvoiceItemRequest> items;
    private BigDecimal discountAmount;
    private PaymentMethod paymentMethod;
    private BigDecimal insuranceCoverage;
}
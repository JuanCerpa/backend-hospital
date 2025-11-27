package com.backend.hospital.service;

import com.backend.hospital.dto.*;
import com.backend.hospital.model.*;
import com.backend.hospital.model.enums.InvoiceStatus;
import com.backend.hospital.model.enums.PaymentMethod;
import com.backend.hospital.repository.InvoiceRepository;
import com.backend.hospital.repository.AppointmentRepository;
import com.backend.hospital.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PatientService patientService;

    @Autowired
    private AppointmentService appointmentService;

    public InvoiceDto createInvoice(CreateInvoiceRequest request) {
        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new RuntimeException("Cita no encontrada"));
        }

        Patient patient = appointment != null ? appointment.getPatient() :
                patientRepository.findById(1L).orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        BigDecimal subtotal = request.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal taxAmount = subtotal.multiply(BigDecimal.valueOf(0.16));

        BigDecimal discountAmount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;

        BigDecimal totalAmount = subtotal.add(taxAmount).subtract(discountAmount);

        BigDecimal insuranceCoverage = request.getInsuranceCoverage() != null ?
                request.getInsuranceCoverage() : BigDecimal.ZERO;
        BigDecimal patientPortion = totalAmount.subtract(insuranceCoverage);

        if (patientPortion.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("La cobertura del seguro no puede exceder el total");
        }

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setPatient(patient);
        invoice.setAppointment(appointment);
        invoice.setIssueDate(LocalDateTime.now());
        invoice.setDueDate(LocalDateTime.now().plusDays(15));
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(taxAmount);
        invoice.setDiscountAmount(discountAmount);
        invoice.setTotalAmount(totalAmount);
        invoice.setStatus(InvoiceStatus.PENDING);
        invoice.setPaymentMethod(request.getPaymentMethod());
        invoice.setInsuranceCoverage(insuranceCoverage);
        invoice.setPatientPortion(patientPortion);
        invoice.setCreatedAt(LocalDateTime.now());

        Invoice savedInvoice = invoiceRepository.save(invoice);

        List<InvoiceItem> invoiceItems = request.getItems().stream()
                .map(itemRequest -> {
                    InvoiceItem item = new InvoiceItem();
                    item.setInvoice(savedInvoice);
                    item.setDescription(itemRequest.getDescription());
                    item.setQuantity(itemRequest.getQuantity());
                    item.setUnitPrice(itemRequest.getUnitPrice());
                    item.setTotalPrice(itemRequest.getUnitPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
                    return item;
                })
                .collect(Collectors.toList());

        savedInvoice.setItems(invoiceItems);

        Invoice finalInvoice = invoiceRepository.save(savedInvoice);
        return convertToDto(finalInvoice);
    }

    public InvoiceDto getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada"));
        return convertToDto(invoice);
    }

    public InvoiceDto getInvoiceByNumber(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada"));
        return convertToDto(invoice);
    }

    public List<InvoiceDto> getPatientInvoices(String patientEmail) {
        Patient patient = patientRepository.findByUserEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        return invoiceRepository.findByPatientId(patient.getId()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Page<InvoiceDto> getAllInvoices(Pageable pageable) {
        return invoiceRepository.findAll(pageable)
                .map(this::convertToDto);
    }

    public List<InvoiceDto> getInvoicesByStatus(InvoiceStatus status) {
        return invoiceRepository.findByStatus(status).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public InvoiceDto updateInvoiceStatus(Long id, InvoiceStatus status, PaymentMethod paymentMethod) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada"));

        invoice.setStatus(status);
        if (paymentMethod != null) {
            invoice.setPaymentMethod(paymentMethod);
        }

        if (status == InvoiceStatus.PAID) {
            invoice.setDueDate(LocalDateTime.now());
        }

        Invoice updatedInvoice = invoiceRepository.save(invoice);
        return convertToDto(updatedInvoice);
    }

    public void deleteInvoice(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada"));
        invoiceRepository.delete(invoice);
    }

    public Double getTotalRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        Double revenue = invoiceRepository.getTotalRevenue(startDate, endDate);
        return revenue != null ? revenue : 0.0;
    }

    public Long getInvoiceCountByStatus(InvoiceStatus status) {
        return invoiceRepository.countByStatus(status);
    }

    private String generateInvoiceNumber() {
        return "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private InvoiceDto convertToDto(Invoice invoice) {
        List<InvoiceItemDto> itemDtos = invoice.getItems().stream()
                .map(this::convertToItemDto)
                .collect(Collectors.toList());

        AppointmentDto appointmentDto = null;
        if (invoice.getAppointment() != null) {
            appointmentDto = appointmentService.convertToDto(invoice.getAppointment());
        }

        return new InvoiceDto(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                patientService.convertToDto(invoice.getPatient()),
                appointmentDto,
                invoice.getIssueDate(),
                invoice.getDueDate(),
                invoice.getSubtotal(),
                invoice.getTaxAmount(),
                invoice.getDiscountAmount(),
                invoice.getTotalAmount(),
                invoice.getStatus(),
                invoice.getPaymentMethod(),
                invoice.getInsuranceCoverage(),
                invoice.getPatientPortion(),
                itemDtos,
                invoice.getCreatedAt()
        );
    }

    private InvoiceItemDto convertToItemDto(InvoiceItem item) {
        return new InvoiceItemDto(
                item.getId(),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalPrice()
        );
    }
}
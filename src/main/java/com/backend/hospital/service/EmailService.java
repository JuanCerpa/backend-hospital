package com.backend.hospital.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendAppointmentConfirmation(String toEmail, String patientName, String doctorName,
                                            String appointmentDate, String appointmentNumber) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Confirmación de Cita Médica - " + appointmentNumber);

            String htmlContent = buildAppointmentConfirmationEmail(patientName, doctorName, appointmentDate, appointmentNumber);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Error al enviar email de confirmación", e);
        }
    }

    @Async
    public void sendInvoice(String toEmail, String patientName, String invoiceNumber, Double amount) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Factura - " + invoiceNumber);

            String htmlContent = buildInvoiceEmail(patientName, invoiceNumber, amount);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Error al enviar factura por email", e);
        }
    }

    @Async
    public void sendPasswordReset(String toEmail, String resetToken) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Restablecimiento de Contraseña");

            String htmlContent = buildPasswordResetEmail(resetToken);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Error al enviar email de restablecimiento", e);
        }
    }

    private String buildAppointmentConfirmationEmail(String patientName, String doctorName,
                                                     String appointmentDate, String appointmentNumber) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #4CAF50; color: white; padding: 10px; text-align: center; }
                    .content { padding: 20px; background: #f9f9f9; }
                    .footer { text-align: center; padding: 10px; font-size: 12px; color: #666; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h2>Confirmación de Cita Médica</h2>
                    </div>
                    <div class="content">
                        <p>Estimado(a) %s,</p>
                        <p>Su cita médica ha sido confirmada:</p>
                        <ul>
                            <li><strong>Número de Cita:</strong> %s</li>
                            <li><strong>Doctor:</strong> %s</li>
                            <li><strong>Fecha y Hora:</strong> %s</li>
                        </ul>
                        <p>Por favor, llegue 15 minutos antes de su cita.</p>
                    </div>
                    <div class="footer">
                        <p>Hospital Management System</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(patientName, appointmentNumber, doctorName, appointmentDate);
    }

    private String buildInvoiceEmail(String patientName, String invoiceNumber, Double amount) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #2196F3; color: white; padding: 10px; text-align: center; }
                    .content { padding: 20px; background: #f9f9f9; }
                    .amount { font-size: 24px; color: #2196F3; font-weight: bold; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h2>Factura Generada</h2>
                    </div>
                    <div class="content">
                        <p>Estimado(a) %s,</p>
                        <p>Se ha generado una nueva factura:</p>
                        <ul>
                            <li><strong>Número de Factura:</strong> %s</li>
                            <li><strong>Monto Total:</strong> <span class="amount">$%.2f</span></li>
                        </ul>
                        <p>Puede acceder a su factura desde el portal del paciente.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(patientName, invoiceNumber, amount);
    }

    private String buildPasswordResetEmail(String resetToken) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #FF9800; color: white; padding: 10px; text-align: center; }
                    .token { background: #f0f0f0; padding: 10px; text-align: center; font-size: 18px; margin: 20px 0; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h2>Restablecimiento de Contraseña</h2>
                    </div>
                    <div class="content">
                        <p>Ha solicitado restablecer su contraseña.</p>
                        <p>Utilice el siguiente token para restablecer su contraseña:</p>
                        <div class="token">%s</div>
                        <p>Este token expirará en 1 hora.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(resetToken);
    }
}
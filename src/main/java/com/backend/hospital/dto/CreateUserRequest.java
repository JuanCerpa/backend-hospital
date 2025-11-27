package com.backend.hospital.dto;

import com.backend.hospital.model.enums.Gender;
import com.backend.hospital.model.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private UserRole role;
    private String address;

    private String licenseNumber;
    private String specialty;
    private Double consultationFee;
}
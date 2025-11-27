package com.backend.hospital.dto;

import com.backend.hospital.model.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String profileImage;
}
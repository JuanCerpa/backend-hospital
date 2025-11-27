package com.backend.hospital.dto;


import com.backend.hospital.model.enums.Gender;
import com.backend.hospital.model.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private UserRole role;
    private String address;
    private String profileImage;
    private Boolean enabled;
    private LocalDateTime createdAt;
}
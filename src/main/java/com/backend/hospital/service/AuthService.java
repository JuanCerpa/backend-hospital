package com.backend.hospital.service;

import com.backend.hospital.dto.*;
import com.backend.hospital.model.User;
import com.backend.hospital.model.Patient;
import com.backend.hospital.model.Doctor;
import com.backend.hospital.model.enums.UserRole;
import com.backend.hospital.repository.UserRepository;
import com.backend.hospital.repository.PatientRepository;
import com.backend.hospital.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

@Service
@Transactional
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserService userService;

    public JwtResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String jwt = jwtService.generateToken((org.springframework.security.core.userdetails.User) authentication.getPrincipal());
        String refreshToken = jwtService.generateRefreshToken((org.springframework.security.core.userdetails.User) authentication.getPrincipal());

        UserDto userDto = userService.convertToDto(user);

        return new JwtResponse(jwt, refreshToken, userDto);
    }

    public JwtResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        String refreshToken = refreshTokenRequest.getRefreshToken();

        if (!jwtService.validateToken(refreshToken)) {
            throw new RuntimeException("Refresh token inválido");
        }

        String username = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
        );

        String newToken = jwtService.generateToken(userDetails);
        String newRefreshToken = jwtService.generateRefreshToken(userDetails);

        UserDto userDto = userService.convertToDto(user);
        return new JwtResponse(newToken, newRefreshToken, userDto);
    }

    public UserDto register(CreateUserRequest createUserRequest) {
        if (userRepository.existsByEmail(createUserRequest.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        User user = new User();
        user.setEmail(createUserRequest.getEmail());
        user.setPassword(passwordEncoder.encode(createUserRequest.getPassword()));
        user.setFirstName(createUserRequest.getFirstName());
        user.setLastName(createUserRequest.getLastName());
        user.setPhone(createUserRequest.getPhone());
        user.setDateOfBirth(createUserRequest.getDateOfBirth());
        user.setGender(createUserRequest.getGender());
        user.setRole(createUserRequest.getRole());
        user.setAddress(createUserRequest.getAddress());
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        if (createUserRequest.getRole() == UserRole.PATIENT) {
            Patient patient = new Patient();
            patient.setUser(savedUser);
            patient.setBloodType(null);
            patient.setInsuranceProvider(null);
            patient.setInsurancePolicyNumber(null);
            patient.setEmergencyContactName(null);
            patient.setEmergencyContactPhone(null);
            patient.setEmergencyContactRelationship(null);
            patientRepository.save(patient);

        } else if (createUserRequest.getRole() == UserRole.DOCTOR) {
            Doctor doctor = new Doctor();
            doctor.setUser(savedUser);
            doctor.setLicenseNumber(createUserRequest.getLicenseNumber());
            doctor.setSpecialty(createUserRequest.getSpecialty());
            doctor.setConsultationFee(BigDecimal.valueOf(createUserRequest.getConsultationFee()));
            doctor.setYearsExperience(0);
            doctor.setRating(0.0);
            doctor.setTotalReviews(0);
            doctorRepository.save(doctor);
        }

        return userService.convertToDto(savedUser);
    }

    public void changePassword(ChangePasswordRequest changePasswordRequest, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(changePasswordRequest.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Contraseña actual incorrecta");
        }

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        userRepository.save(user);
    }
}
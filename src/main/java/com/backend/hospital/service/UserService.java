package com.backend.hospital.service;

import com.backend.hospital.dto.UserDto;
import com.backend.hospital.dto.UpdateUserRequest;
import com.backend.hospital.model.User;
import com.backend.hospital.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserDto getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return convertToDto(user);
    }

    public UserDto updateUser(String email, UpdateUserRequest updateRequest) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        user.setFirstName(updateRequest.getFirstName());
        user.setLastName(updateRequest.getLastName());
        user.setPhone(updateRequest.getPhone());
        user.setDateOfBirth(updateRequest.getDateOfBirth());
        user.setGender(updateRequest.getGender());
        user.setAddress(updateRequest.getAddress());
        user.setProfileImage(updateRequest.getProfileImage());

        User updatedUser = userRepository.save(user);
        return convertToDto(updatedUser);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return convertToDto(user);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        user.setEnabled(false);
        userRepository.save(user);
    }

    public UserDto convertToDto(User user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getDateOfBirth(),
                user.getGender(),
                user.getRole(),
                user.getAddress(),
                user.getProfileImage(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }
}
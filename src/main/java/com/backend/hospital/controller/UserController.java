package com.backend.hospital.controller;

import com.backend.hospital.dto.ApiResponse;
import com.backend.hospital.dto.UpdateUserRequest;
import com.backend.hospital.dto.UserDto;
import com.backend.hospital.service.JwtService;
import com.backend.hospital.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@RequestHeader("Authorization") String token) {
        String userEmail = extractEmailFromToken(token);
        UserDto userDto = userService.getCurrentUser(userEmail);
        return ResponseEntity.ok(ApiResponse.success(userDto, "Perfil obtenido exitosamente"));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserDto>> updateCurrentUser(
            @Valid @RequestBody UpdateUserRequest updateRequest,
            @RequestHeader("Authorization") String token) {

        String userEmail = extractEmailFromToken(token);
        UserDto userDto = userService.updateUser(userEmail, updateRequest);
        return ResponseEntity.ok(ApiResponse.success(userDto, "Perfil actualizado exitosamente"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users, "Usuarios obtenidos exitosamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        UserDto userDto = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(userDto, "Usuario obtenido exitosamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Usuario eliminado exitosamente"));
    }

    private String extractEmailFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwt = token.substring(7);
            return jwtService.extractUsername(jwt);
        }
        throw new RuntimeException("Token inválido");
    }
}
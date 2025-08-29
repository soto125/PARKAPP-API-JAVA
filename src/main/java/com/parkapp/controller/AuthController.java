package com.parkapp.controller;

import com.parkapp.dto.UserDto;
import com.parkapp.entity.User;
import com.parkapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * POST /api/auth/register - Registro de nuevo usuario
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar que el email no exista
            if (userService.existsByEmail(request.getEmail())) {
                response.put("success", false);
                response.put("message", "El email ya está registrado");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Verificar que el teléfono no exista (si se proporciona)
            if (request.getPhone() != null && userService.existsByPhone(request.getPhone())) {
                response.put("success", false);
                response.put("message", "El teléfono ya está registrado");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Crear usuario con password hash
            User newUser = userService.createUserWithPassword(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getPassword(),
                request.getUserType()
            );
            
            // Convertir a DTO para respuesta (sin password)
            UserDto userDto = new UserDto(newUser);
            
            response.put("success", true);
            response.put("message", "Usuario registrado exitosamente");
            response.put("user", userDto);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error interno del servidor: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * POST /api/auth/login - Login de usuario
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar credenciales
            User user = userService.authenticateUser(request.getEmail(), request.getPassword());
            
            if (user != null && user.getIsActive()) {
                UserDto userDto = new UserDto(user);
                
                response.put("success", true);
                response.put("message", "Login exitoso");
                response.put("user", userDto);
                
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Credenciales inválidas o usuario inactivo");
                return ResponseEntity.status(401).body(response);
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error interno del servidor: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // DTOs para request
    public static class RegisterRequest {
        private String name;
        private String email;
        private String phone;
        private String password;
        private User.UserType userType;
        
        // Getters y setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public User.UserType getUserType() { return userType; }
        public void setUserType(User.UserType userType) { this.userType = userType; }
    }

    public static class LoginRequest {
        private String email;
        private String password;
        
        // Getters y setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}

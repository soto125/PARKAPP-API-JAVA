package com.parkapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class HealthController {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment environment;

    /**
     * GET /api/health - Endpoint de salud de la aplicación
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> healthStatus = new HashMap<>();
        
        try {
            // Verificar conexión a la base de datos
            try (Connection connection = dataSource.getConnection()) {
                boolean isValid = connection.isValid(5);
                healthStatus.put("database", isValid ? "UP" : "DOWN");
            }
        } catch (Exception e) {
            healthStatus.put("database", "DOWN");
            healthStatus.put("database_error", e.getMessage());
        }

        // Información de la aplicación
        healthStatus.put("application", "ParkApp API");
        healthStatus.put("status", "UP");
        healthStatus.put("timestamp", System.currentTimeMillis());
        healthStatus.put("version", "1.0.0");
        
        // Información del perfil activo
        String[] activeProfiles = environment.getActiveProfiles();
        healthStatus.put("profiles", activeProfiles.length > 0 ? activeProfiles : new String[]{"default"});

        return ResponseEntity.ok(healthStatus);
    }

    /**
     * GET /api/info - Información de la aplicación
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        
        info.put("app", Map.of(
            "name", "ParkApp API",
            "description", "Backend API for parking reservation system",
            "version", "1.0.0"
        ));
        
        info.put("build", Map.of(
            "java", System.getProperty("java.version"),
            "spring-boot", "3.3.2"
        ));

        return ResponseEntity.ok(info);
    }
}

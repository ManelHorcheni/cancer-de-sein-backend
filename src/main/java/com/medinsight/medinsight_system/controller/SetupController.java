package com.medinsight.medinsight_system.controller;

import com.medinsight.medinsight_system.model.Role;
import com.medinsight.medinsight_system.model.User;
import com.medinsight.medinsight_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * ⚠️ CONTRÔLEUR TEMPORAIRE - À SUPPRIMER EN PRODUCTION
 * Permet de diagnostiquer et créer manuellement les utilisateurs
 */
@RestController
@RequestMapping("/api/setup")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200"})
public class SetupController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Crée l'utilisateur admin manuellement
     * Appelez: POST http://localhost:8080/api/setup/create-admin
     */
    @PostMapping("/create-admin")
    public ResponseEntity<Map<String, Object>> createAdmin() {
        Map<String, Object> response = new HashMap<>();

        // Vérifier si l'admin existe déjà
        if (userRepository.findByEmail("admin@medinsight.com").isPresent()) {
            response.put("success", false);
            response.put("message", "L'admin existe déjà");
            return ResponseEntity.ok(response);
        }

        try {
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("System");
            admin.setEmail("admin@medinsight.com");
            admin.setUsername("admin@medinsight.com");

            // Encoder le mot de passe
            String rawPassword = "Admin123!";
            String encodedPassword = passwordEncoder.encode(rawPassword);
            admin.setPassword(encodedPassword);

            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);
            admin.setPhone("+212600000000");
            admin.setAddress("Casablanca, Maroc");

            User savedAdmin = userRepository.save(admin);

            response.put("success", true);
            response.put("message", "Admin créé avec succès");
            response.put("email", savedAdmin.getEmail());
            response.put("role", savedAdmin.getRole());
            response.put("passwordEncoded", encodedPassword.substring(0, 20) + "...");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Crée tous les utilisateurs de démonstration
     * Appelez: POST http://localhost:8080/api/setup/create-all-users
     */
    @PostMapping("/create-all-users")
    public ResponseEntity<Map<String, Object>> createAllUsers() {
        Map<String, Object> response = new HashMap<>();
        int created = 0;

        // Admin
        if (userRepository.findByEmail("admin@medinsight.com").isEmpty()) {
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("System");
            admin.setEmail("admin@medinsight.com");
            admin.setUsername("admin@medinsight.com");
            admin.setPassword(passwordEncoder.encode("Admin123!"));
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);
            admin.setPhone("+212600000000");
            admin.setAddress("Casablanca, Maroc");
            userRepository.save(admin);
            created++;
        }

        // Doctor
        if (userRepository.findByEmail("doctor@medinsight.com").isEmpty()) {
            User doctor = new User();
            doctor.setFirstName("Jean");
            doctor.setLastName("Martin");
            doctor.setEmail("doctor@medinsight.com");
            doctor.setUsername("doctor@medinsight.com");
            doctor.setPassword(passwordEncoder.encode("Doctor123!"));
            doctor.setRole(Role.DOCTOR);
            doctor.setEnabled(true);
            doctor.setPhone("+212611111111");
            doctor.setAddress("Rabat, Maroc");
            userRepository.save(doctor);
            created++;
        }

        // Patient
        if (userRepository.findByEmail("patient@medinsight.com").isEmpty()) {
            User patient = new User();
            patient.setFirstName("Marie");
            patient.setLastName("Dupont");
            patient.setEmail("patient@medinsight.com");
            patient.setUsername("patient@medinsight.com");
            patient.setPassword(passwordEncoder.encode("Patient123!"));
            patient.setRole(Role.PATIENT);
            patient.setEnabled(true);
            patient.setPhone("+212622222222");
            patient.setAddress("Marrakech, Maroc");
            userRepository.save(patient);
            created++;
        }

        response.put("success", true);
        response.put("message", created + " utilisateur(s) créé(s)");
        response.put("totalUsers", userRepository.count());

        return ResponseEntity.ok(response);
    }

    /**
     * Liste tous les utilisateurs (pour vérification)
     * Appelez: GET http://localhost:8080/api/setup/list-users
     */
    @GetMapping("/list-users")
    public ResponseEntity<Map<String, Object>> listUsers() {
        Map<String, Object> response = new HashMap<>();

        try {
            var users = userRepository.findAll();  // ← Ça peut causer une exception

            response.put("total", users.size());
            response.put("users", users.stream().map(user -> {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("email", user.getEmail());
                userInfo.put("role", user.getRole());
                userInfo.put("enabled", user.isEnabled());
                userInfo.put("hasPassword", user.getPassword() != null && !user.getPassword().isEmpty());
                return userInfo;
            }).toList());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // Log l'erreur
            System.err.println("Erreur dans listUsers: " + e.getMessage());
            e.printStackTrace();

            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Supprime tous les utilisateurs (pour réinitialiser)
     * Appelez: DELETE http://localhost:8080/api/setup/delete-all-users
     */
    @DeleteMapping("/delete-all-users")
    public ResponseEntity<Map<String, Object>> deleteAllUsers() {
        Map<String, Object> response = new HashMap<>();

        long count = userRepository.count();
        userRepository.deleteAll();

        response.put("success", true);
        response.put("message", count + " utilisateur(s) supprimé(s)");

        return ResponseEntity.ok(response);
    }

    /**
     * Test du mot de passe
     * Appelez: POST http://localhost:8080/api/setup/test-password?email=admin@medinsight.com&password=Admin123!
     */
    @PostMapping("/test-password")
    public ResponseEntity<Map<String, Object>> testPassword(
            @RequestParam String email,
            @RequestParam String password) {

        Map<String, Object> response = new HashMap<>();

        var userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Utilisateur non trouvé");
            return ResponseEntity.ok(response);
        }

        User user = userOpt.get();
        boolean matches = passwordEncoder.matches(password, user.getPassword());

        response.put("success", matches);
        response.put("message", matches ? "Mot de passe correct ✓" : "Mot de passe incorrect ✗");
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("enabled", user.isEnabled());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/test-simple")
    public ResponseEntity<Map<String, Object>> testSimple() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Test 1 : Vérifier que le contrôleur fonctionne
            response.put("controller", "OK");

            // Test 2 : Vérifier que le repository est injecté
            response.put("repository", userRepository != null ? "INJECTED" : "NULL");

            // Test 3 : Compter les utilisateurs
            if (userRepository != null) {
                long count = userRepository.count();
                response.put("userCount", count);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", e.getClass().getName() + ": " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
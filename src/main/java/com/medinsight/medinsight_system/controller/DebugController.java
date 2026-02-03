package com.medinsight.medinsight_system.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import com.medinsight.medinsight_system.repository.UserRepository;
import com.medinsight.medinsight_system.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * CONTRÔLEUR DE DEBUG - À SUPPRIMER EN PRODUCTION
 * Ce contrôleur permet de vérifier l'état des utilisateurs et des mots de passe
 */
@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200"})
public class DebugController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/check-user/{email}")
    public ResponseEntity<Map<String, Object>> checkUser(@PathVariable String email) {
        Map<String, Object> response = new HashMap<>();

        var userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            response.put("exists", false);
            response.put("message", "Utilisateur non trouvé");
            return ResponseEntity.ok(response);
        }

        User user = userOpt.get();
        response.put("exists", true);
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("enabled", user.isEnabled());
        response.put("hasPassword", user.getPassword() != null && !user.getPassword().isEmpty());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/test-password")
    public ResponseEntity<Map<String, Object>> testPassword(
            @RequestParam String email,
            @RequestParam String rawPassword) {

        Map<String, Object> response = new HashMap<>();

        var userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            response.put("match", false);
            response.put("message", "Utilisateur non trouvé");
            return ResponseEntity.ok(response);
        }

        User user = userOpt.get();
        boolean matches = passwordEncoder.matches(rawPassword, user.getPassword());

        response.put("match", matches);
        response.put("message", matches ? "Mot de passe correct" : "Mot de passe incorrect");

        return ResponseEntity.ok(response);
    }
}
package com.medinsight.medinsight_system.controller;

import com.medinsight.medinsight_system.dto.AuthRequestDTO;
import com.medinsight.medinsight_system.dto.AuthResponseDTO;
import com.medinsight.medinsight_system.dto.RegisterRequestDTO;
import com.medinsight.medinsight_system.dto.UserResponseDTO;
import com.medinsight.medinsight_system.model.User;
import com.medinsight.medinsight_system.repository.UserRepository;
import com.medinsight.medinsight_system.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:8501"})
public class AuthController {
    private final AuthService authService;
    private final UserRepository userRepository;

    // PUBLIC: Login pour tous
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
        AuthResponseDTO response = authService.authenticate(request);
        return ResponseEntity.ok(response);
    }

    // PUBLIC: Inscription initiale (pour le premier admin) - SÉCURISÉ
    @PostMapping("/public/register")
    public ResponseEntity<UserResponseDTO> publicRegister(@Valid @RequestBody RegisterRequestDTO request) {
        // Vérifier si des utilisateurs existent déjà
        long userCount = userRepository.count();

        if (userCount > 0) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(null);
        }

        // Forcer le rôle ADMIN pour le premier utilisateur
        if (!"ADMIN".equalsIgnoreCase(request.getRole())) {
            request.setRole("ADMIN");
        }

        UserResponseDTO user = authService.register(request);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    // PUBLIC: Inscription pour tous (dans votre cas) - MODIFIEZ selon vos besoins
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        // Décidez de la logique :
        // Option 1: Toujours autoriser (développement)
        // Option 2: Autoriser seulement si pas d'utilisateurs (premier admin)
        // Option 3: Autoriser avec certaines restrictions

        // ICI: Pour votre cas, autorisez toujours l'inscription
        UserResponseDTO user = authService.register(request);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    // ADMIN ONLY: Lister tous les utilisateurs
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        List<UserResponseDTO> users = authService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    // ADMIN ONLY: Mettre à jour un utilisateur
    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody RegisterRequestDTO request) {
        UserResponseDTO user = authService.updateUser(id, request);
        return ResponseEntity.ok(user);
    }

    // ADMIN ONLY: Supprimer un utilisateur
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        authService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // ADMIN ONLY: Activer/Désactiver un utilisateur
    @PatchMapping("/users/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> toggleUserStatus(@PathVariable Long id) {
        authService.toggleUserStatus(id);
        return ResponseEntity.ok().build();
    }

    // DOCTOR ONLY: Générer lien Streamlit
    @GetMapping("/streamlit-access")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<String> getStreamlitAccess() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        String streamlitLink = authService.generateStreamlitAccessLink(email);
        return ResponseEntity.ok(streamlitLink);
    }

    // PUBLIC: Vérifier token Streamlit
    @GetMapping("/verify-streamlit-token")
    public ResponseEntity<UserResponseDTO> verifyStreamlitToken(@RequestParam String token) {
        // TODO: Implémenter la logique de vérification
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    // Récupérer l'utilisateur courant
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Convertir en DTO
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        dto.setPhone(user.getPhone());
        dto.setAddress(user.getAddress());
        dto.setEnabled(user.isEnabled());
        dto.setCreatedAt(user.getCreatedAt());

        return ResponseEntity.ok(dto);
    }
}
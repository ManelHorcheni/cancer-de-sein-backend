package com.medinsight.medinsight_system.config;

import com.medinsight.medinsight_system.model.User;
import com.medinsight.medinsight_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Order(1)  // Exécuter en premier
@Profile("!test")  // Ne pas exécuter pendant les tests
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Démarrage de DataInitializer ===");

        try {
            // Attendre un peu pour que la DB soit prête
            Thread.sleep(2000);

            System.out.println("=== Réinitialisation des mots de passe ===");

            // ADMIN
            userRepository.findByEmail("admin@medinsight.com")
                    .ifPresentOrElse(
                            admin -> {
                                String encodedPassword = passwordEncoder.encode("Admin123!");
                                System.out.println("Nouveau hash BCrypt pour admin: " + encodedPassword);
                                admin.setPassword(encodedPassword);
                                //admin.setEnabled(true);
                                userRepository.save(admin);
                                System.out.println("✅ Mot de passe admin réinitialisé");
                            },
                            () -> System.out.println("⚠️ Admin non trouvé, création nécessaire")
                    );

            // DOCTOR
            userRepository.findByEmail("doctor@medinsight.com")
                    .ifPresentOrElse(
                            doctor -> {
                                doctor.setPassword(passwordEncoder.encode("Doctor123!"));
                                userRepository.save(doctor);
                                System.out.println("✅ Mot de passe doctor réinitialisé");
                            },
                            () -> System.out.println("⚠️ Doctor non trouvé")
                    );

            // PATIENT
            userRepository.findByEmail("patient@medinsight.com")
                    .ifPresentOrElse(
                            patient -> {
                                patient.setPassword(passwordEncoder.encode("Patient123!"));
                                userRepository.save(patient);
                                System.out.println("✅ Mot de passe patient réinitialisé");
                            },
                            () -> System.out.println("⚠️ Patient non trouvé")
                    );

            System.out.println("=== DataInitializer terminé avec succès ===");

        } catch (Exception e) {
            System.err.println("⚠️ ERREUR dans DataInitializer: " + e.getMessage());
            System.err.println("Continuer le démarrage sans initialisation...");
        }
    }
}
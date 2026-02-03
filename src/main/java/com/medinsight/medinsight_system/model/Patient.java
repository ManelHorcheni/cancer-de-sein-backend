package com.medinsight.medinsight_system.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String lastName;

    @Email(message = "Email invalide")
    private String email;

    @Pattern(regexp = "^[0-9\\s\\+\\-]{8,20}$", message = "Numéro de téléphone invalide")
    private String phone;

    @Size(max = 1000, message = "L'historique médical ne doit pas dépasser 1000 caractères")
    private String medicalHistory;

    @Min(value = 0, message = "L'âge ne peut pas être négatif")
    @Max(value = 150, message = "Âge invalide")
    private Integer age;

    // Constructeurs
    public Patient() {}

    public Patient(String firstName, String lastName, String email, String phone, String medicalHistory, int age) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.medicalHistory = medicalHistory;
        this.age = age;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
}

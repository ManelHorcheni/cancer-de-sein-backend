package com.medinsight.medinsight_system.model;

public enum Role {
    // Les 3 acteurs demandés
    ADMIN("Administrateur système"),
    DOCTOR("Médecin"),
    PATIENT("Patient");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

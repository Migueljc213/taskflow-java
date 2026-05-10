package com.taskflow.domain.enums;

// Enum demonstra tipo seguro para roles - sem magic strings
public enum Role {
    ADMIN("Administrador"),
    USER("Usuário");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

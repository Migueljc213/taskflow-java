package com.taskflow.dto.response;

// Record Java 16+: imutável, compacto, ideal para DTOs de resposta
// Gera automaticamente: construtor, getters, equals, hashCode, toString
public record AuthResponse(
        String token,
        String tokenType,
        String username,
        String email,
        String fullName,
        String role
) {
    // Método factory para criar com tipo padrão "Bearer"
    public static AuthResponse of(String token, String username, String email,
                                  String fullName, String role) {
        return new AuthResponse(token, "Bearer", username, email, fullName, role);
    }
}

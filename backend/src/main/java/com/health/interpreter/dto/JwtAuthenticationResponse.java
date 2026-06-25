package com.health.interpreter.dto;

public record JwtAuthenticationResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    String username,
    String email,
    String role
) {
    public JwtAuthenticationResponse(String accessToken, String refreshToken, String username, String email, String role) {
        this(accessToken, refreshToken, "Bearer", username, email, role);
    }
}

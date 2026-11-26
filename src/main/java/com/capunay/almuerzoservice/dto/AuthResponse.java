package com.capunay.almuerzoservice.dto;

/**
 * Respuesta de autenticación con el token JWT generado.
 */
public record AuthResponse(
        String token,
        String tipo,
        String email,
        String nombre,
        String rol
) {
    public AuthResponse(String token, String email, String nombre, String rol) {
        this(token, "Bearer", email, nombre, rol);
    }
}

package com.capunay.almuerzoservice.dto;

import java.time.LocalDateTime;

/**
 * Respuesta estándar para errores de la API.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}

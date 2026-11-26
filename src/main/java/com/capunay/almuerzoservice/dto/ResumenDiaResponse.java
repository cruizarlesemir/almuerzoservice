package com.capunay.almuerzoservice.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Resumen diario de almuerzos vendidos y monto total para el usuario autenticado.
 */
public record ResumenDiaResponse(
        LocalDate fecha,
        long totalPedidos,
        int totalAlmuerzos,
        BigDecimal montoTotal
) {
}

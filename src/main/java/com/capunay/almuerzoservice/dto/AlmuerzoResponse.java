package com.capunay.almuerzoservice.dto;

import com.capunay.almuerzoservice.entity.Almuerzo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de salida de un pedido de almuerzo, incluyendo el total calculado.
 */
public record AlmuerzoResponse(
        Long id,
        String cliente,
        String plato,
        Integer cantidad,
        BigDecimal precio,
        BigDecimal total,
        LocalDate fechaPedido,
        Boolean entregado
) {
    public static AlmuerzoResponse fromEntity(Almuerzo almuerzo) {
        return new AlmuerzoResponse(
                almuerzo.getId(),
                almuerzo.getCliente(),
                almuerzo.getPlato(),
                almuerzo.getCantidad(),
                almuerzo.getPrecio(),
                almuerzo.calcularTotal(),
                almuerzo.getFechaPedido(),
                almuerzo.getEntregado()
        );
    }
}

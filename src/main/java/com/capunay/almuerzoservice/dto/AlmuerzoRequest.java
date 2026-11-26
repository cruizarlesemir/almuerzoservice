package com.capunay.almuerzoservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos de entrada para crear o actualizar un pedido de almuerzo.
 */
public record AlmuerzoRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(max = 100, message = "El cliente no debe exceder 100 caracteres")
        String cliente,

        @NotBlank(message = "El plato es obligatorio")
        @Size(max = 100, message = "El plato no debe exceder 100 caracteres")
        String plato,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        Integer cantidad,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 6, fraction = 2, message = "El precio debe tener máximo 6 enteros y 2 decimales")
        BigDecimal precio,

        Boolean entregado
) {
}

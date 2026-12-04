package com.papeleria.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank(message = "El código de barras es obligatorio")
        @Size(max = 30, message = "El código de barras no debe superar 30 caracteres")
        String codigoBarras,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no debe superar 100 caracteres")
        String nombre,

        @NotNull(message = "El precio de venta sugerido es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio de venta sugerido debe ser mayor a 0")
        BigDecimal precioVentaSugerido,

        @NotNull(message = "El stock actual es obligatorio")
        @Min(value = 0, message = "El stock actual no puede ser negativo")
        Integer stockActual,

        @NotNull(message = "El stock mínimo es obligatorio")
        @Min(value = 1, message = "El stock mínimo debe ser al menos 1")
        Integer stockMinimo
) {
}

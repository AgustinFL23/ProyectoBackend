package com.papeleria.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DetalleCompraRequest(
        @NotNull(message = "El producto es obligatorio")
        Integer idProducto,

        @NotNull(message = "La cantidad recibida es obligatoria")
        @Positive(message = "La cantidad recibida debe ser mayor a 0")
        Integer cantidadRecibida,

        @NotNull(message = "El precio de compra unitario es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio de compra unitario debe ser mayor a 0")
        BigDecimal precioCompraUnitario
) {
}

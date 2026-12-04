package com.papeleria.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record VentaRequest(
        @NotNull(message = "La sesión de caja es obligatoria")
        Integer idSesion,

        @NotEmpty(message = "La venta debe tener al menos un detalle")
        List<@Valid DetalleVentaRequest> detalles
) {
}

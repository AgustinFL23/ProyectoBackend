package com.papeleria.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CompraRequest(
        @NotNull(message = "El proveedor es obligatorio")
        Integer idProveedor,

        @NotEmpty(message = "La compra debe tener al menos un detalle")
        List<@Valid DetalleCompraRequest> detalles
) {
}

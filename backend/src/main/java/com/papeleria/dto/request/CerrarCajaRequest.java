package com.papeleria.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CerrarCajaRequest(
        @NotNull(message = "El monto final es obligatorio")
        @DecimalMin(value = "0.00", message = "El monto final no puede ser negativo")
        BigDecimal montoFinal
) {
}

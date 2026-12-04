package com.papeleria.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CajaSesionRequest(
        @NotNull(message = "El turno es obligatorio")
        Integer idTurno,

        LocalDate fecha,

        @NotNull(message = "El monto inicial es obligatorio")
        @DecimalMin(value = "0.00", message = "El monto inicial no puede ser negativo")
        BigDecimal montoInicial
) {
}

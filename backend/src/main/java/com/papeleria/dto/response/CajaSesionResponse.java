package com.papeleria.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CajaSesionResponse(
        Integer idSesion,
        Integer idTurno,
        String nombreTurno,
        LocalDate fecha,
        BigDecimal montoInicial,
        BigDecimal montoFinal,
        String estado
) {
}

package com.papeleria.dto.response;

import java.time.LocalDateTime;

public record IncidenciaResponse(
        Integer idIncidencia,
        Integer idProveedor,
        String nombreProveedor,
        LocalDateTime fechaReporte,
        String tipoFallo,
        String descripcion,
        String severidad
) {
}

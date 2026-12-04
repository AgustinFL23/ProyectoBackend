package com.papeleria.dto.response;

import java.time.LocalTime;

public record TurnoResponse(
        Integer idTurno,
        String nombreTurno,
        LocalTime horaInicio,
        LocalTime horaFin
) {
}

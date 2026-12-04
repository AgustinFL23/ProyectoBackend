package com.papeleria.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalTime;

public record TurnoRequest(
        @NotBlank(message = "El nombre del turno es obligatorio")
        @Pattern(regexp = "Matutino|Vespertino", message = "El turno debe ser Matutino o Vespertino")
        String nombreTurno,

        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaInicio,

        @NotNull(message = "La hora de fin es obligatoria")
        LocalTime horaFin
) {
}

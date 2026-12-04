package com.papeleria.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record IncidenciaRequest(
        @NotNull(message = "El proveedor es obligatorio")
        Integer idProveedor,

        @NotBlank(message = "El tipo de fallo es obligatorio")
        @Size(max = 50, message = "El tipo de fallo no debe superar 50 caracteres")
        String tipoFallo,

        String descripcion,

        @Pattern(regexp = "Baja|Media|Alta", message = "La severidad debe ser Baja, Media o Alta")
        String severidad,

        Boolean notificarProveedor
) {
}

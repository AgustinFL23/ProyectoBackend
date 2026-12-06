package com.papeleria.dto.response;

import java.time.LocalDateTime;

public record EmpleadoAdminResponse(
        Integer idEmpleado,
        String nombre,
        String email,
        String rol,
        Boolean activo,
        LocalDateTime fechaCreacion
) {
}

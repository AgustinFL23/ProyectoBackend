package com.papeleria.dto.response;

public record EmpleadoResponse(
        Integer idEmpleado,
        String nombre,
        String email,
        String rol
) {
}

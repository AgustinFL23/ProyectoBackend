package com.papeleria.dto.response;

public record LoginResponse(
        String token,
        String tipo,
        EmpleadoResponse empleado
) {
}

package com.papeleria.dto.response;

public record ProveedorResponse(
        Integer idProveedor,
        String nombreEmpresa,
        String contactoNombre,
        String telefono,
        String email
) {
}

package com.papeleria.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProveedorRequest(
        @NotBlank(message = "El nombre de la empresa es obligatorio")
        @Size(max = 100, message = "El nombre de la empresa no debe superar 100 caracteres")
        String nombreEmpresa,

        @Size(max = 100, message = "El contacto no debe superar 100 caracteres")
        String contactoNombre,

        @Size(max = 15, message = "El teléfono no debe superar 15 caracteres")
        String telefono,

        @Email(message = "El email no tiene un formato válido")
        @Size(max = 100, message = "El email no debe superar 100 caracteres")
        String email
) {
}

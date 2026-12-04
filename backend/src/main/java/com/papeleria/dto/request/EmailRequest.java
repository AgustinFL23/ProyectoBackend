package com.papeleria.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailRequest(
        @NotBlank(message = "El destinatario es obligatorio")
        @Email(message = "El destinatario no tiene un formato válido")
        String destinatario,

        @NotBlank(message = "El asunto es obligatorio")
        String asunto,

        @NotBlank(message = "El cuerpo del correo es obligatorio")
        String cuerpo
) {
}

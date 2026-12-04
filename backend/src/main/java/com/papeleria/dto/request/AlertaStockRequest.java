package com.papeleria.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AlertaStockRequest(
        @NotBlank(message = "El destinatario es obligatorio")
        @Email(message = "El destinatario no tiene un formato válido")
        String destinatario
) {
}

package com.papeleria.dto.response;

public record EmailResponse(
        boolean enviado,
        String mensaje
) {
}

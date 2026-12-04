package com.papeleria.dto.response;

public record FileResponse(
        String nombre,
        String url,
        long tamanio,
        String tipoContenido
) {
}

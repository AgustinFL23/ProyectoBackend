package com.papeleria.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(
        Integer idVenta,
        Integer idSesion,
        LocalDateTime fechaHora,
        BigDecimal total,
        List<DetalleVentaResponse> detalles
) {
}

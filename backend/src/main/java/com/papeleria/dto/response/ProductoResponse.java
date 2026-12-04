package com.papeleria.dto.response;

import java.math.BigDecimal;

public record ProductoResponse(
        Integer idProducto,
        String codigoBarras,
        String nombre,
        BigDecimal precioVentaSugerido,
        Integer stockActual,
        Integer stockMinimo,
        boolean stockBajo
) {
}

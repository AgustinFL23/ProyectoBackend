package com.papeleria.dto.response;

import java.math.BigDecimal;

public record DetalleVentaResponse(
        Integer idDetalleVenta,
        Integer idProducto,
        String nombreProducto,
        Integer cantidad,
        BigDecimal costoCompraUnitario,
        BigDecimal precioVentaUnitario,
        BigDecimal subtotal
) {
}

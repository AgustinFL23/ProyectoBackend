package com.papeleria.dto.response;

import java.math.BigDecimal;

public record DetalleCompraResponse(
        Integer idDetalleCompra,
        Integer idProducto,
        String nombreProducto,
        Integer cantidadRecibida,
        BigDecimal precioCompraUnitario,
        BigDecimal subtotal
) {
}

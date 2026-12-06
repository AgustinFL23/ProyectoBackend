package com.papeleria.mapper;

import com.papeleria.dto.response.BitacoraResponse;
import com.papeleria.dto.response.CajaSesionResponse;
import com.papeleria.dto.response.CompraResponse;
import com.papeleria.dto.response.DetalleCompraResponse;
import com.papeleria.dto.response.DetalleVentaResponse;
import com.papeleria.dto.response.EmpleadoAdminResponse;
import com.papeleria.dto.response.EmpleadoResponse;
import com.papeleria.dto.response.IncidenciaResponse;
import com.papeleria.dto.response.ProductoResponse;
import com.papeleria.dto.response.ProveedorResponse;
import com.papeleria.dto.response.TurnoResponse;
import com.papeleria.dto.response.VentaResponse;
import com.papeleria.entity.Bitacora;
import com.papeleria.entity.CajaSesion;
import com.papeleria.entity.Compra;
import com.papeleria.entity.DetalleCompra;
import com.papeleria.entity.DetalleVenta;
import com.papeleria.entity.Empleado;
import com.papeleria.entity.IncidenciaProveedor;
import com.papeleria.entity.Producto;
import com.papeleria.entity.Proveedor;
import com.papeleria.entity.Turno;
import com.papeleria.entity.Venta;

import java.util.List;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static ProveedorResponse toResponse(Proveedor p) {
        if (p == null) {
            return null;
        }
        return new ProveedorResponse(
                p.getIdProveedor(),
                p.getNombreEmpresa(),
                p.getContactoNombre(),
                p.getTelefono(),
                p.getEmail()
        );
    }

    public static ProductoResponse toResponse(Producto p) {
        if (p == null) {
            return null;
        }
        boolean stockBajo = p.getStockActual() != null
                && p.getStockMinimo() != null
                && p.getStockActual() <= p.getStockMinimo();
        return new ProductoResponse(
                p.getIdProducto(),
                p.getCodigoBarras(),
                p.getNombre(),
                p.getPrecioVentaSugerido(),
                p.getStockActual(),
                p.getStockMinimo(),
                stockBajo
        );
    }

    public static IncidenciaResponse toResponse(IncidenciaProveedor i) {
        if (i == null) {
            return null;
        }
        Proveedor p = i.getProveedor();
        return new IncidenciaResponse(
                i.getIdIncidencia(),
                p != null ? p.getIdProveedor() : null,
                p != null ? p.getNombreEmpresa() : null,
                i.getFechaReporte(),
                i.getTipoFallo(),
                i.getDescripcion(),
                i.getSeveridad()
        );
    }

    public static TurnoResponse toResponse(Turno t) {
        if (t == null) {
            return null;
        }
        return new TurnoResponse(
                t.getIdTurno(),
                t.getNombreTurno(),
                t.getHoraInicio(),
                t.getHoraFin()
        );
    }

    public static CajaSesionResponse toResponse(CajaSesion c) {
        if (c == null) {
            return null;
        }
        Turno t = c.getTurno();
        return new CajaSesionResponse(
                c.getIdSesion(),
                t != null ? t.getIdTurno() : null,
                t != null ? t.getNombreTurno() : null,
                c.getFecha(),
                c.getMontoInicial(),
                c.getMontoFinal(),
                c.getEstado()
        );
    }

    public static DetalleCompraResponse toResponse(DetalleCompra d) {
        if (d == null) {
            return null;
        }
        Producto p = d.getProducto();
        return new DetalleCompraResponse(
                d.getIdDetalleCompra(),
                p != null ? p.getIdProducto() : null,
                p != null ? p.getNombre() : null,
                d.getCantidadRecibida(),
                d.getPrecioCompraUnitario(),
                d.getSubtotal()
        );
    }

    public static CompraResponse toResponse(Compra c, List<DetalleCompra> detalles) {
        if (c == null) {
            return null;
        }
        Proveedor p = c.getProveedor();
        List<DetalleCompraResponse> det = detalles == null
                ? List.of()
                : detalles.stream().map(DtoMapper::toResponse).toList();
        return new CompraResponse(
                c.getIdCompra(),
                p != null ? p.getIdProveedor() : null,
                p != null ? p.getNombreEmpresa() : null,
                c.getFechaCompra(),
                c.getTotalCompra(),
                det
        );
    }

    public static DetalleVentaResponse toResponse(DetalleVenta d) {
        if (d == null) {
            return null;
        }
        Producto p = d.getProducto();
        return new DetalleVentaResponse(
                d.getIdDetalleVenta(),
                p != null ? p.getIdProducto() : null,
                p != null ? p.getNombre() : null,
                d.getCantidad(),
                d.getCostoCompraUnitario(),
                d.getPrecioVentaUnitario(),
                d.getSubtotal()
        );
    }

    public static VentaResponse toResponse(Venta v, List<DetalleVenta> detalles) {
        if (v == null) {
            return null;
        }
        CajaSesion s = v.getCajaSesion();
        List<DetalleVentaResponse> det = detalles == null
                ? List.of()
                : detalles.stream().map(DtoMapper::toResponse).toList();
        return new VentaResponse(
                v.getIdVenta(),
                s != null ? s.getIdSesion() : null,
                v.getFechaHora(),
                v.getTotal(),
                det
        );
    }

    public static EmpleadoResponse toResponse(Empleado e) {
        if (e == null) {
            return null;
        }
        return new EmpleadoResponse(
                e.getIdEmpleado(),
                e.getNombre(),
                e.getEmail(),
                e.getRol() != null ? e.getRol().name() : null
        );
    }

    public static EmpleadoAdminResponse toAdminResponse(Empleado e) {
        if (e == null) {
            return null;
        }
        return new EmpleadoAdminResponse(
                e.getIdEmpleado(),
                e.getNombre(),
                e.getEmail(),
                e.getRol() != null ? e.getRol().name() : null,
                e.getActivo(),
                e.getFechaCreacion()
        );
    }

    public static BitacoraResponse toResponse(Bitacora b) {
        if (b == null) {
            return null;
        }
        Empleado e = b.getEmpleado();
        return new BitacoraResponse(
                b.getIdBitacora(),
                e != null ? e.getIdEmpleado() : null,
                b.getEmailEmpleado(),
                b.getAccion(),
                b.getDescripcion(),
                b.getMetodo(),
                b.getRuta(),
                b.getEstado(),
                b.getIp(),
                b.getExito(),
                b.getFechaHora()
        );
    }
}

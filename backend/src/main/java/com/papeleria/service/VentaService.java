package com.papeleria.service;

import com.papeleria.dto.request.DetalleVentaRequest;
import com.papeleria.dto.request.VentaRequest;
import com.papeleria.dto.response.VentaResponse;
import com.papeleria.entity.CajaSesion;
import com.papeleria.entity.DetalleCompra;
import com.papeleria.entity.DetalleVenta;
import com.papeleria.entity.Producto;
import com.papeleria.entity.Venta;
import com.papeleria.exception.BusinessException;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.DetalleCompraRepository;
import com.papeleria.repository.DetalleVentaRepository;
import com.papeleria.repository.ProductoRepository;
import com.papeleria.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final CajaSesionService cajaSesionService;
    private final ProductoService productoService;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<VentaResponse> listar() {
        return ventaRepository.findAll().stream()
                .map(venta -> DtoMapper.toResponse(venta,
                        detalleVentaRepository.findByVentaIdVenta(venta.getIdVenta())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarPorSesion(Integer idSesion) {
        cajaSesionService.buscarEntidad(idSesion);
        return ventaRepository.findByCajaSesionIdSesion(idSesion).stream()
                .map(venta -> DtoMapper.toResponse(venta,
                        detalleVentaRepository.findByVentaIdVenta(venta.getIdVenta())))
                .toList();
    }

    @Transactional(readOnly = true)
    public VentaResponse obtener(Integer id) {
        Venta venta = buscarEntidad(id);
        return DtoMapper.toResponse(venta, detalleVentaRepository.findByVentaIdVenta(id));
    }

    @Transactional
    public VentaResponse crear(VentaRequest request) {
        CajaSesion sesion = cajaSesionService.buscarEntidad(request.idSesion());
        if (!"Abierta".equalsIgnoreCase(sesion.getEstado())) {
            throw new BusinessException("La sesión de caja no está abierta");
        }

        Venta venta = ventaRepository.save(Venta.builder()
                .cajaSesion(sesion)
                .fechaHora(LocalDateTime.now())
                .total(BigDecimal.ZERO)
                .build());

        List<DetalleVenta> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVentaRequest detalleRequest : request.detalles()) {
            Producto producto = productoService.buscarEntidad(detalleRequest.idProducto());

            if (producto.getStockActual() < detalleRequest.cantidad()) {
                throw new BusinessException("Stock insuficiente para el producto " + producto.getNombre()
                        + ". Disponible: " + producto.getStockActual());
            }

            DetalleCompra ultimaCompra = detalleCompraRepository
                    .findTopByProductoIdProductoOrderByCompraFechaCompraDesc(producto.getIdProducto())
                    .orElseThrow(() -> new BusinessException("No existe una compra registrada para el producto "
                            + producto.getNombre() + "; no se puede determinar el costo"));

            BigDecimal precioVenta = detalleRequest.precioVentaUnitario() != null
                    ? detalleRequest.precioVentaUnitario()
                    : producto.getPrecioVentaSugerido();

            BigDecimal subtotal = precioVenta.multiply(BigDecimal.valueOf(detalleRequest.cantidad()));

            detalles.add(DetalleVenta.builder()
                    .venta(venta)
                    .producto(producto)
                    .cantidad(detalleRequest.cantidad())
                    .costoCompraUnitario(ultimaCompra.getPrecioCompraUnitario())
                    .precioVentaUnitario(precioVenta)
                    .subtotal(subtotal)
                    .build());

            producto.setStockActual(producto.getStockActual() - detalleRequest.cantidad());
            productoRepository.save(producto);
            total = total.add(subtotal);
        }

        List<DetalleVenta> guardados = detalleVentaRepository.saveAll(detalles);
        venta.setTotal(total);
        venta = ventaRepository.save(venta);

        return DtoMapper.toResponse(venta, guardados);
    }

    @Transactional(readOnly = true)
    public Venta buscarEntidad(Integer id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id " + id));
    }
}

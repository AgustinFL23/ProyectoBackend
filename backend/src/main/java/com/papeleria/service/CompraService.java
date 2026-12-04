package com.papeleria.service;

import com.papeleria.dto.request.CompraRequest;
import com.papeleria.dto.request.DetalleCompraRequest;
import com.papeleria.dto.response.CompraResponse;
import com.papeleria.entity.Compra;
import com.papeleria.entity.DetalleCompra;
import com.papeleria.entity.Producto;
import com.papeleria.entity.Proveedor;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.CompraRepository;
import com.papeleria.repository.DetalleCompraRepository;
import com.papeleria.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompraService {

    private final CompraRepository compraRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final ProveedorService proveedorService;
    private final ProductoService productoService;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<CompraResponse> listar() {
        return compraRepository.findAll().stream()
                .map(compra -> DtoMapper.toResponse(compra,
                        detalleCompraRepository.findByCompraIdCompra(compra.getIdCompra())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CompraResponse obtener(Integer id) {
        Compra compra = buscarEntidad(id);
        return DtoMapper.toResponse(compra, detalleCompraRepository.findByCompraIdCompra(id));
    }

    @Transactional
    public CompraResponse crear(CompraRequest request) {
        Proveedor proveedor = proveedorService.buscarEntidad(request.idProveedor());

        Compra compra = compraRepository.save(Compra.builder()
                .proveedor(proveedor)
                .fechaCompra(LocalDateTime.now())
                .totalCompra(BigDecimal.ZERO)
                .build());

        List<DetalleCompra> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleCompraRequest detalleRequest : request.detalles()) {
            Producto producto = productoService.buscarEntidad(detalleRequest.idProducto());
            BigDecimal subtotal = detalleRequest.precioCompraUnitario()
                    .multiply(BigDecimal.valueOf(detalleRequest.cantidadRecibida()));

            detalles.add(DetalleCompra.builder()
                    .compra(compra)
                    .producto(producto)
                    .cantidadRecibida(detalleRequest.cantidadRecibida())
                    .precioCompraUnitario(detalleRequest.precioCompraUnitario())
                    .subtotal(subtotal)
                    .build());

            producto.setStockActual(producto.getStockActual() + detalleRequest.cantidadRecibida());
            productoRepository.save(producto);
            total = total.add(subtotal);
        }

        List<DetalleCompra> guardados = detalleCompraRepository.saveAll(detalles);
        compra.setTotalCompra(total);
        compra = compraRepository.save(compra);

        return DtoMapper.toResponse(compra, guardados);
    }

    @Transactional(readOnly = true)
    public Compra buscarEntidad(Integer id) {
        return compraRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compra no encontrada con id " + id));
    }
}

package com.papeleria.service;

import com.papeleria.dto.request.ProductoRequest;
import com.papeleria.dto.response.ProductoResponse;
import com.papeleria.entity.Producto;
import com.papeleria.exception.BusinessException;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Integer id) {
        return DtoMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        validarCodigoUnico(request.codigoBarras(), null);
        Producto producto = Producto.builder()
                .codigoBarras(request.codigoBarras())
                .nombre(request.nombre())
                .precioVentaSugerido(request.precioVentaSugerido())
                .stockActual(request.stockActual())
                .stockMinimo(request.stockMinimo())
                .build();
        return DtoMapper.toResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Integer id, ProductoRequest request) {
        Producto producto = buscarEntidad(id);
        validarCodigoUnico(request.codigoBarras(), id);
        producto.setCodigoBarras(request.codigoBarras());
        producto.setNombre(request.nombre());
        producto.setPrecioVentaSugerido(request.precioVentaSugerido());
        producto.setStockActual(request.stockActual());
        producto.setStockMinimo(request.stockMinimo());
        return DtoMapper.toResponse(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Integer id) {
        Producto producto = buscarEntidad(id);
        productoRepository.delete(producto);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarStockBajo() {
        return productoRepository.findProductosConStockBajo().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Producto buscarEntidad(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + id));
    }

    private void validarCodigoUnico(String codigoBarras, Integer idActual) {
        productoRepository.findByCodigoBarras(codigoBarras).ifPresent(existente -> {
            if (idActual == null || !existente.getIdProducto().equals(idActual)) {
                throw new BusinessException("Ya existe un producto con el código de barras " + codigoBarras);
            }
        });
    }
}

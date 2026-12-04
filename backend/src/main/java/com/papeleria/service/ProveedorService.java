package com.papeleria.service;

import com.papeleria.dto.request.ProveedorRequest;
import com.papeleria.dto.response.ProveedorResponse;
import com.papeleria.entity.Proveedor;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    @Transactional(readOnly = true)
    public List<ProveedorResponse> listar() {
        return proveedorRepository.findAll().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProveedorResponse obtener(Integer id) {
        return DtoMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    public ProveedorResponse crear(ProveedorRequest request) {
        Proveedor proveedor = Proveedor.builder()
                .nombreEmpresa(request.nombreEmpresa())
                .contactoNombre(request.contactoNombre())
                .telefono(request.telefono())
                .email(request.email())
                .build();
        return DtoMapper.toResponse(proveedorRepository.save(proveedor));
    }

    @Transactional
    public ProveedorResponse actualizar(Integer id, ProveedorRequest request) {
        Proveedor proveedor = buscarEntidad(id);
        proveedor.setNombreEmpresa(request.nombreEmpresa());
        proveedor.setContactoNombre(request.contactoNombre());
        proveedor.setTelefono(request.telefono());
        proveedor.setEmail(request.email());
        return DtoMapper.toResponse(proveedorRepository.save(proveedor));
    }

    @Transactional
    public void eliminar(Integer id) {
        Proveedor proveedor = buscarEntidad(id);
        proveedorRepository.delete(proveedor);
    }

    @Transactional(readOnly = true)
    public Proveedor buscarEntidad(Integer id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con id " + id));
    }
}

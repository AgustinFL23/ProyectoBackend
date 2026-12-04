package com.papeleria.service;

import com.papeleria.dto.request.IncidenciaRequest;
import com.papeleria.dto.response.IncidenciaResponse;
import com.papeleria.entity.IncidenciaProveedor;
import com.papeleria.entity.Proveedor;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.IncidenciaProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidenciaProveedorService {

    private final IncidenciaProveedorRepository incidenciaRepository;
    private final ProveedorService proveedorService;
    private final EmailService emailService;

    @Transactional(readOnly = true)
    public List<IncidenciaResponse> listar() {
        return incidenciaRepository.findAll().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IncidenciaResponse> listarPorProveedor(Integer idProveedor) {
        proveedorService.buscarEntidad(idProveedor);
        return incidenciaRepository.findByProveedorIdProveedor(idProveedor).stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidenciaResponse obtener(Integer id) {
        return DtoMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    public IncidenciaResponse crear(IncidenciaRequest request) {
        Proveedor proveedor = proveedorService.buscarEntidad(request.idProveedor());
        IncidenciaProveedor incidencia = IncidenciaProveedor.builder()
                .proveedor(proveedor)
                .fechaReporte(LocalDateTime.now())
                .tipoFallo(request.tipoFallo())
                .descripcion(request.descripcion())
                .severidad(request.severidad())
                .build();
        IncidenciaProveedor guardada = incidenciaRepository.save(incidencia);

        if (Boolean.TRUE.equals(request.notificarProveedor())) {
            emailService.enviarIncidenciaProveedor(proveedor, guardada);
        }
        return DtoMapper.toResponse(guardada);
    }

    @Transactional
    public void eliminar(Integer id) {
        IncidenciaProveedor incidencia = buscarEntidad(id);
        incidenciaRepository.delete(incidencia);
    }

    @Transactional(readOnly = true)
    public IncidenciaProveedor buscarEntidad(Integer id) {
        return incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incidencia no encontrada con id " + id));
    }
}

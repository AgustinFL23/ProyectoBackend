package com.papeleria.service;

import com.papeleria.dto.request.CajaSesionRequest;
import com.papeleria.dto.request.CerrarCajaRequest;
import com.papeleria.dto.response.CajaSesionResponse;
import com.papeleria.entity.CajaSesion;
import com.papeleria.entity.Turno;
import com.papeleria.exception.BusinessException;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.CajaSesionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CajaSesionService {

    private final CajaSesionRepository cajaSesionRepository;
    private final TurnoService turnoService;

    @Transactional(readOnly = true)
    public List<CajaSesionResponse> listar() {
        return cajaSesionRepository.findAll().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CajaSesionResponse> listarAbiertas() {
        return cajaSesionRepository.findByEstado("Abierta").stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CajaSesionResponse obtener(Integer id) {
        return DtoMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    public CajaSesionResponse abrir(CajaSesionRequest request) {
        Turno turno = turnoService.buscarEntidad(request.idTurno());
        CajaSesion sesion = CajaSesion.builder()
                .turno(turno)
                .fecha(request.fecha() != null ? request.fecha() : LocalDate.now())
                .montoInicial(request.montoInicial())
                .estado("Abierta")
                .build();
        return DtoMapper.toResponse(cajaSesionRepository.save(sesion));
    }

    @Transactional
    public CajaSesionResponse cerrar(Integer id, CerrarCajaRequest request) {
        CajaSesion sesion = buscarEntidad(id);
        if (!"Abierta".equalsIgnoreCase(sesion.getEstado())) {
            throw new BusinessException("La sesión de caja ya está cerrada");
        }
        sesion.setMontoFinal(request.montoFinal());
        sesion.setEstado("Cerrada");
        return DtoMapper.toResponse(cajaSesionRepository.save(sesion));
    }

    @Transactional(readOnly = true)
    public CajaSesion buscarEntidad(Integer id) {
        return cajaSesionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sesión de caja no encontrada con id " + id));
    }
}

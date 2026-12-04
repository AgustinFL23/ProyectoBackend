package com.papeleria.service;

import com.papeleria.dto.request.TurnoRequest;
import com.papeleria.dto.response.TurnoResponse;
import com.papeleria.entity.Turno;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.TurnoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TurnoService {

    private final TurnoRepository turnoRepository;

    @Transactional(readOnly = true)
    public List<TurnoResponse> listar() {
        return turnoRepository.findAll().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TurnoResponse obtener(Integer id) {
        return DtoMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    public TurnoResponse crear(TurnoRequest request) {
        Turno turno = Turno.builder()
                .nombreTurno(request.nombreTurno())
                .horaInicio(request.horaInicio())
                .horaFin(request.horaFin())
                .build();
        return DtoMapper.toResponse(turnoRepository.save(turno));
    }

    @Transactional
    public TurnoResponse actualizar(Integer id, TurnoRequest request) {
        Turno turno = buscarEntidad(id);
        turno.setNombreTurno(request.nombreTurno());
        turno.setHoraInicio(request.horaInicio());
        turno.setHoraFin(request.horaFin());
        return DtoMapper.toResponse(turnoRepository.save(turno));
    }

    @Transactional
    public void eliminar(Integer id) {
        Turno turno = buscarEntidad(id);
        turnoRepository.delete(turno);
    }

    @Transactional(readOnly = true)
    public Turno buscarEntidad(Integer id) {
        return turnoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno no encontrado con id " + id));
    }
}

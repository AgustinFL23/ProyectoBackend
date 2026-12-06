package com.papeleria.service;

import com.papeleria.dto.request.EmpleadoCreateRequest;
import com.papeleria.dto.request.EmpleadoUpdateRequest;
import com.papeleria.dto.response.EmpleadoAdminResponse;
import com.papeleria.entity.Empleado;
import com.papeleria.entity.RolEmpleado;
import com.papeleria.exception.BusinessException;
import com.papeleria.exception.ConflictException;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.EmpleadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<EmpleadoAdminResponse> listar() {
        return empleadoRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre")).stream()
                .map(DtoMapper::toAdminResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmpleadoAdminResponse obtener(Integer id) {
        return DtoMapper.toAdminResponse(buscarEntidad(id));
    }

    @Transactional
    public EmpleadoAdminResponse crear(EmpleadoCreateRequest request) {
        String email = normalizarEmail(request.email());
        validarEmailUnico(email, null);

        Empleado empleado = Empleado.builder()
                .nombre(request.nombre().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .rol(request.rol())
                .activo(request.activo() == null || request.activo())
                .build();

        return DtoMapper.toAdminResponse(empleadoRepository.save(empleado));
    }

    @Transactional
    public EmpleadoAdminResponse actualizar(Integer id, EmpleadoUpdateRequest request, Integer idAutenticado) {
        Empleado empleado = buscarEntidad(id);
        String email = normalizarEmail(request.email());
        validarEmailUnico(email, id);

        boolean nuevoActivo = request.activo() == null
                ? Boolean.TRUE.equals(empleado.getActivo())
                : request.activo();

        if (id.equals(idAutenticado) && !nuevoActivo) {
            throw new BusinessException("No puedes desactivar tu propio usuario");
        }

        boolean eraGerenteActivo = Boolean.TRUE.equals(empleado.getActivo())
                && empleado.getRol() == RolEmpleado.GERENTE;
        boolean seguiraGerenteActivo = nuevoActivo && request.rol() == RolEmpleado.GERENTE;

        if (eraGerenteActivo
                && !seguiraGerenteActivo
                && empleadoRepository.countByRolAndActivoTrue(RolEmpleado.GERENTE) <= 1) {
            throw new BusinessException("No se puede dejar el sistema sin gerentes activos");
        }

        empleado.setNombre(request.nombre().trim());
        empleado.setEmail(email);
        empleado.setRol(request.rol());
        empleado.setActivo(nuevoActivo);

        if (request.password() != null && !request.password().isBlank()) {
            empleado.setPassword(passwordEncoder.encode(request.password()));
        }

        return DtoMapper.toAdminResponse(empleadoRepository.save(empleado));
    }

    private Empleado buscarEntidad(Integer id) {
        return empleadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado con id " + id));
    }

    private void validarEmailUnico(String email, Integer idActual) {
        empleadoRepository.findByEmailIgnoreCase(email).ifPresent(existente -> {
            if (idActual == null || !existente.getIdEmpleado().equals(idActual)) {
                throw new ConflictException("Ya existe un empleado con el correo " + email);
            }
        });
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

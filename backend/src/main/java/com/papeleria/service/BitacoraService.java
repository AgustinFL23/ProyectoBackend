package com.papeleria.service;

import com.papeleria.dto.response.BitacoraResponse;
import com.papeleria.entity.Bitacora;
import com.papeleria.entity.Empleado;
import com.papeleria.mapper.DtoMapper;
import com.papeleria.repository.BitacoraRepository;
import com.papeleria.repository.EmpleadoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BitacoraService {

    private final BitacoraRepository bitacoraRepository;
    private final EmpleadoRepository empleadoRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(Integer idEmpleado, String email, String accion, String descripcion,
                          String metodo, String ruta, Integer estado, String ip, boolean exito) {
        try {
            Empleado empleado = null;
            if (idEmpleado != null) {
                empleado = empleadoRepository.findById(idEmpleado).orElse(null);
            }
            Bitacora bitacora = Bitacora.builder()
                    .empleado(empleado)
                    .emailEmpleado(email != null ? email : (empleado != null ? empleado.getEmail() : null))
                    .accion(accion)
                    .descripcion(descripcion)
                    .metodo(metodo)
                    .ruta(ruta)
                    .estado(estado)
                    .ip(ip)
                    .exito(exito)
                    .build();
            bitacoraRepository.save(bitacora);
        } catch (Exception e) {
            log.error("No se pudo registrar en bitácora: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<BitacoraResponse> listar(String email, String accion, Pageable pageable) {
        boolean filtroEmail = email != null && !email.isBlank();
        boolean filtroAccion = accion != null && !accion.isBlank();

        Page<Bitacora> pagina;
        if (filtroEmail && filtroAccion) {
            pagina = bitacoraRepository.findByEmailEmpleadoContainingIgnoreCaseAndAccionContainingIgnoreCase(
                    email, accion, pageable);
        } else if (filtroEmail) {
            pagina = bitacoraRepository.findByEmailEmpleadoContainingIgnoreCase(email, pageable);
        } else if (filtroAccion) {
            pagina = bitacoraRepository.findByAccionContainingIgnoreCase(accion, pageable);
        } else {
            pagina = bitacoraRepository.findAll(pageable);
        }
        return pagina.map(DtoMapper::toResponse);
    }
}

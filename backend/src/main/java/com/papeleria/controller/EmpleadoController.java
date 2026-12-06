package com.papeleria.controller;

import com.papeleria.dto.request.EmpleadoCreateRequest;
import com.papeleria.dto.request.EmpleadoUpdateRequest;
import com.papeleria.dto.response.EmpleadoAdminResponse;
import com.papeleria.security.EmpleadoPrincipal;
import com.papeleria.service.EmpleadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/empleados")
@RequiredArgsConstructor
@Tag(name = "Empleados", description = "Gestión de empleados del sistema")
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    @GetMapping
    @Operation(summary = "Listar empleados")
    public List<EmpleadoAdminResponse> listar() {
        return empleadoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener empleado por id")
    public EmpleadoAdminResponse obtener(@PathVariable Integer id) {
        return empleadoService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear empleado")
    public ResponseEntity<EmpleadoAdminResponse> crear(@Valid @RequestBody EmpleadoCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(empleadoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar empleado")
    public EmpleadoAdminResponse actualizar(@PathVariable Integer id,
                                            @Valid @RequestBody EmpleadoUpdateRequest request,
                                            @AuthenticationPrincipal EmpleadoPrincipal principal) {
        return empleadoService.actualizar(id, request, principal.getIdEmpleado());
    }
}

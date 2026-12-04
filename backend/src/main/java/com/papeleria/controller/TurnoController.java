package com.papeleria.controller;

import com.papeleria.dto.request.TurnoRequest;
import com.papeleria.dto.response.TurnoResponse;
import com.papeleria.service.TurnoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/turnos")
@RequiredArgsConstructor
@Tag(name = "Turnos", description = "Gestión de turnos de trabajo")
public class TurnoController {

    private final TurnoService turnoService;

    @GetMapping
    @Operation(summary = "Listar turnos")
    public List<TurnoResponse> listar() {
        return turnoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener turno por id")
    public TurnoResponse obtener(@PathVariable Integer id) {
        return turnoService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear turno")
    public ResponseEntity<TurnoResponse> crear(@Valid @RequestBody TurnoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(turnoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar turno")
    public TurnoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody TurnoRequest request) {
        return turnoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar turno")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        turnoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

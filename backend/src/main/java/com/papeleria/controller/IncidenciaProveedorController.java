package com.papeleria.controller;

import com.papeleria.dto.request.IncidenciaRequest;
import com.papeleria.dto.response.IncidenciaResponse;
import com.papeleria.service.IncidenciaProveedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incidencias")
@RequiredArgsConstructor
@Tag(name = "Incidencias", description = "Registro de incidencias de proveedores")
public class IncidenciaProveedorController {

    private final IncidenciaProveedorService incidenciaService;

    @GetMapping
    @Operation(summary = "Listar incidencias")
    public List<IncidenciaResponse> listar() {
        return incidenciaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener incidencia por id")
    public IncidenciaResponse obtener(@PathVariable Integer id) {
        return incidenciaService.obtener(id);
    }

    @GetMapping("/proveedor/{idProveedor}")
    @Operation(summary = "Listar incidencias de un proveedor")
    public List<IncidenciaResponse> listarPorProveedor(@PathVariable Integer idProveedor) {
        return incidenciaService.listarPorProveedor(idProveedor);
    }

    @PostMapping
    @Operation(summary = "Registrar incidencia (puede notificar al proveedor por correo)")
    public ResponseEntity<IncidenciaResponse> crear(@Valid @RequestBody IncidenciaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(incidenciaService.crear(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar incidencia")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        incidenciaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

package com.papeleria.controller;

import com.papeleria.dto.request.CajaSesionRequest;
import com.papeleria.dto.request.CerrarCajaRequest;
import com.papeleria.dto.response.CajaSesionResponse;
import com.papeleria.service.CajaSesionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cajas")
@RequiredArgsConstructor
@Tag(name = "Cajas", description = "Apertura y cierre de sesiones de caja")
public class CajaSesionController {

    private final CajaSesionService cajaSesionService;

    @GetMapping
    @Operation(summary = "Listar sesiones de caja")
    public List<CajaSesionResponse> listar() {
        return cajaSesionService.listar();
    }

    @GetMapping("/abiertas")
    @Operation(summary = "Listar sesiones de caja abiertas")
    public List<CajaSesionResponse> listarAbiertas() {
        return cajaSesionService.listarAbiertas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener sesión de caja por id")
    public CajaSesionResponse obtener(@PathVariable Integer id) {
        return cajaSesionService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Abrir sesión de caja")
    public ResponseEntity<CajaSesionResponse> abrir(@Valid @RequestBody CajaSesionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cajaSesionService.abrir(request));
    }

    @PutMapping("/{id}/cerrar")
    @Operation(summary = "Cerrar sesión de caja")
    public CajaSesionResponse cerrar(@PathVariable Integer id, @Valid @RequestBody CerrarCajaRequest request) {
        return cajaSesionService.cerrar(id, request);
    }
}

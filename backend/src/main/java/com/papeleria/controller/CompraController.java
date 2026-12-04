package com.papeleria.controller;

import com.papeleria.dto.request.CompraRequest;
import com.papeleria.dto.response.CompraResponse;
import com.papeleria.service.CompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/compras")
@RequiredArgsConstructor
@Tag(name = "Compras", description = "Registro de compras y actualización de stock")
public class CompraController {

    private final CompraService compraService;

    @GetMapping
    @Operation(summary = "Listar compras")
    public List<CompraResponse> listar() {
        return compraService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener compra por id")
    public CompraResponse obtener(@PathVariable Integer id) {
        return compraService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar compra con detalles e incrementar stock")
    public ResponseEntity<CompraResponse> crear(@Valid @RequestBody CompraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(compraService.crear(request));
    }
}

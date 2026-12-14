package com.papeleria.controller;

import com.papeleria.dto.request.VentaRequest;
import com.papeleria.dto.response.VentaResponse;
import com.papeleria.service.ComprobanteVentaPdfService;
import com.papeleria.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ventas")
@RequiredArgsConstructor
@Tag(name = "Ventas", description = "Registro de ventas y actualización de stock")
public class VentaController {

    private final VentaService ventaService;
    private final ComprobanteVentaPdfService comprobanteVentaPdfService;

    @GetMapping
    @Operation(summary = "Listar ventas")
    public List<VentaResponse> listar() {
        return ventaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener venta por id")
    public VentaResponse obtener(@PathVariable Integer id) {
        return ventaService.obtener(id);
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Descargar comprobante PDF de una venta")
    public ResponseEntity<byte[]> comprobantePdf(@PathVariable Integer id) {
        byte[] pdf = comprobanteVentaPdfService.generar(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"comprobante-venta-" + id + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/sesion/{idSesion}")
    @Operation(summary = "Listar ventas de una sesión de caja")
    public List<VentaResponse> listarPorSesion(@PathVariable Integer idSesion) {
        return ventaService.listarPorSesion(idSesion);
    }

    @PostMapping
    @Operation(summary = "Registrar venta con detalles y descontar stock")
    public ResponseEntity<VentaResponse> crear(@Valid @RequestBody VentaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.crear(request));
    }
}

package com.papeleria.controller;

import com.papeleria.dto.response.BitacoraResponse;
import com.papeleria.service.BitacoraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bitacora")
@RequiredArgsConstructor
@Tag(name = "Bitácora", description = "Consulta de la auditoría de acciones del sistema")
public class BitacoraController {

    private final BitacoraService bitacoraService;

    @GetMapping
    @Operation(summary = "Listar registros de bitácora con filtros opcionales")
    public Page<BitacoraResponse> listar(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String accion,
            @PageableDefault(size = 20, sort = "fechaHora", direction = Sort.Direction.DESC) Pageable pageable) {
        return bitacoraService.listar(email, accion, pageable);
    }
}

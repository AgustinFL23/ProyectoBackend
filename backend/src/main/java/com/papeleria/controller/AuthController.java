package com.papeleria.controller;

import com.papeleria.dto.request.LoginRequest;
import com.papeleria.dto.request.RecuperarPasswordRequest;
import com.papeleria.dto.response.EmpleadoResponse;
import com.papeleria.dto.response.LoginResponse;
import com.papeleria.dto.response.MensajeResponse;
import com.papeleria.security.EmpleadoPrincipal;
import com.papeleria.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio de sesión y recuperación de contraseña")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión con correo y contraseña")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return authService.login(request, httpRequest.getRemoteAddr());
    }

    @PostMapping("/recuperar-password")
    @Operation(summary = "Enviar una nueva contraseña temporal al correo registrado")
    public MensajeResponse recuperarPassword(@Valid @RequestBody RecuperarPasswordRequest request,
                                             HttpServletRequest httpRequest) {
        return authService.recuperarPassword(request.email(), httpRequest.getRemoteAddr());
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener los datos del empleado autenticado")
    public EmpleadoResponse me(Authentication authentication) {
        EmpleadoPrincipal principal = (EmpleadoPrincipal) authentication.getPrincipal();
        return new EmpleadoResponse(
                principal.getIdEmpleado(),
                principal.getNombre(),
                principal.getEmail(),
                principal.getRol().name()
        );
    }
}

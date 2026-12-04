package com.papeleria.service;

import com.papeleria.dto.request.LoginRequest;
import com.papeleria.dto.response.EmpleadoResponse;
import com.papeleria.dto.response.LoginResponse;
import com.papeleria.dto.response.MensajeResponse;
import com.papeleria.entity.Empleado;
import com.papeleria.repository.EmpleadoRepository;
import com.papeleria.security.EmpleadoPrincipal;
import com.papeleria.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String CARACTERES_PASSWORD = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int LONGITUD_PASSWORD = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final BitacoraService bitacoraService;

    public LoginResponse login(LoginRequest request, String ip) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
            EmpleadoPrincipal principal = (EmpleadoPrincipal) authentication.getPrincipal();
            String token = jwtService.generateToken(principal);

            bitacoraService.registrar(
                    principal.getIdEmpleado(),
                    principal.getEmail(),
                    "LOGIN_EXITOSO",
                    "Inicio de sesión exitoso",
                    "POST",
                    "/auth/login",
                    200,
                    ip,
                    true
            );

            return new LoginResponse(
                    token,
                    "Bearer",
                    new EmpleadoResponse(
                            principal.getIdEmpleado(),
                            principal.getNombre(),
                            principal.getEmail(),
                            principal.getRol().name()
                    )
            );
        } catch (AuthenticationException e) {
            bitacoraService.registrar(
                    null,
                    request.email(),
                    "LOGIN_FALLIDO",
                    "Credenciales incorrectas",
                    "POST",
                    "/auth/login",
                    401,
                    ip,
                    false
            );
            throw new BadCredentialsException("Correo o contraseña incorrectos");
        }
    }

    @Transactional
    public MensajeResponse recuperarPassword(String email, String ip) {
        Optional<Empleado> optional = empleadoRepository.findByEmailIgnoreCase(email);

        if (optional.isEmpty() || !Boolean.TRUE.equals(optional.get().getActivo())) {
            bitacoraService.registrar(
                    null,
                    email,
                    "RECUPERAR_PASSWORD",
                    "Correo no registrado o inactivo",
                    "POST",
                    "/auth/recuperar-password",
                    200,
                    ip,
                    false
            );
            return new MensajeResponse("Si el correo está registrado, se envió una nueva contraseña.");
        }

        Empleado empleado = optional.get();
        String nuevaPassword = generarPasswordTemporal();
        String hashAnterior = empleado.getPassword();

        empleado.setPassword(passwordEncoder.encode(nuevaPassword));
        empleadoRepository.save(empleado);

        boolean enviado = emailService.enviar(
                empleado.getEmail(),
                "Recuperación de contraseña - Papelería",
                construirCuerpoRecuperacion(empleado.getNombre(), nuevaPassword)
        );

        if (!enviado) {
            empleado.setPassword(hashAnterior);
            empleadoRepository.save(empleado);
            bitacoraService.registrar(
                    empleado.getIdEmpleado(),
                    empleado.getEmail(),
                    "RECUPERAR_PASSWORD",
                    "No se pudo enviar el correo de recuperación",
                    "POST",
                    "/auth/recuperar-password",
                    200,
                    ip,
                    false
            );
        } else {
            bitacoraService.registrar(
                    empleado.getIdEmpleado(),
                    empleado.getEmail(),
                    "RECUPERAR_PASSWORD",
                    "Contraseña temporal enviada por correo",
                    "POST",
                    "/auth/recuperar-password",
                    200,
                    ip,
                    true
            );
        }

        return new MensajeResponse("Si el correo está registrado, se envió una nueva contraseña.");
    }

    private String generarPasswordTemporal() {
        StringBuilder password = new StringBuilder(LONGITUD_PASSWORD);
        for (int i = 0; i < LONGITUD_PASSWORD; i++) {
            password.append(CARACTERES_PASSWORD.charAt(RANDOM.nextInt(CARACTERES_PASSWORD.length())));
        }
        return password.toString();
    }

    private String construirCuerpoRecuperacion(String nombre, String nuevaPassword) {
        return "Hola " + nombre + ",\n\n"
                + "Se solicitó la recuperación de tu contraseña en el Sistema de Gestión de Papelería.\n\n"
                + "Tu nueva contraseña temporal es: " + nuevaPassword + "\n\n"
                + "Te recomendamos cambiarla después de iniciar sesión.\n\n"
                + "Si no solicitaste este cambio, contacta al gerente del sistema.\n\n"
                + "Atentamente,\nPapelería";
    }
}

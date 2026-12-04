package com.papeleria.config;

import com.papeleria.entity.Empleado;
import com.papeleria.entity.RolEmpleado;
import com.papeleria.repository.EmpleadoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initUsuarios() {
        return args -> {
            crearSiNoExiste(
                    "Gerente General",
                    "gerente@papeleria.com",
                    "Gerente123!",
                    RolEmpleado.GERENTE
            );
            crearSiNoExiste(
                    "Dependiente",
                    "dependiente@papeleria.com",
                    "Dependiente123!",
                    RolEmpleado.DEPENDIENTE
            );
        };
    }

    private void crearSiNoExiste(String nombre, String email, String password, RolEmpleado rol) {
        if (!empleadoRepository.existsByEmailIgnoreCase(email)) {
            Empleado empleado = Empleado.builder()
                    .nombre(nombre)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .rol(rol)
                    .activo(true)
                    .build();
            empleadoRepository.save(empleado);
            log.info("Usuario inicial creado: {} ({})", email, rol);
        }
    }
}

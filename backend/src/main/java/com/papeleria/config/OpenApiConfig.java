package com.papeleria.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token JWT obtenido en /auth/login"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI papeleriaOpenAPI() {
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .info(new Info()
                        .title("API Sistema de Gestión de Papelería")
                        .version("1.0.0")
                        .description("API REST para la gestión de inventario, compras, ventas, proveedores, "
                                + "turnos, cajas, archivos y notificaciones por correo.")
                        .contact(new Contact().name("Equipo Papelería")));
    }
}

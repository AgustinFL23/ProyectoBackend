package com.papeleria.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI papeleriaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Sistema de Gestión de Papelería")
                        .version("1.0.0")
                        .description("API REST para la gestión de inventario, compras, ventas, proveedores, "
                                + "turnos, cajas, archivos y notificaciones por correo.")
                        .contact(new Contact().name("Equipo Papelería")));
    }
}

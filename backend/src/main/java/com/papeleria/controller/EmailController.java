package com.papeleria.controller;

import com.papeleria.dto.request.AlertaStockRequest;
import com.papeleria.dto.request.EmailRequest;
import com.papeleria.dto.response.EmailResponse;
import com.papeleria.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/emails")
@RequiredArgsConstructor
@Tag(name = "Correos", description = "Envío de correos mediante Gmail SMTP local o Brevo en Render")
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/enviar")
    @Operation(summary = "Enviar un correo simple")
    public EmailResponse enviar(@Valid @RequestBody EmailRequest request) {
        boolean enviado = emailService.enviar(request.destinatario(), request.asunto(), request.cuerpo());
        return new EmailResponse(enviado, enviado
                ? "Correo enviado correctamente"
                : "No se pudo enviar el correo. Revisa la configuración del proveedor de correo");
    }

    @PostMapping("/alerta-stock")
    @Operation(summary = "Enviar alerta de productos con stock bajo")
    public EmailResponse alertaStock(@Valid @RequestBody AlertaStockRequest request) {
        boolean enviado = emailService.enviarAlertaStockBajo(request.destinatario());
        return new EmailResponse(enviado, enviado
                ? "Alerta de stock enviada correctamente"
                : "No se pudo enviar la alerta. Revisa la configuración del proveedor de correo");
    }

    @PostMapping("/adjunto")
    @Operation(summary = "Enviar un correo con archivo adjunto almacenado")
    public EmailResponse enviarAdjunto(@RequestParam String destinatario,
                                       @RequestParam String asunto,
                                       @RequestParam String cuerpo,
                                       @RequestParam String archivo) {
        boolean enviado = emailService.enviarConAdjunto(destinatario, asunto, cuerpo, archivo);
        return new EmailResponse(enviado, enviado
                ? "Correo con adjunto enviado correctamente"
                : "No se pudo enviar el correo con adjunto. Revisa la configuración del proveedor y el archivo");
    }
}

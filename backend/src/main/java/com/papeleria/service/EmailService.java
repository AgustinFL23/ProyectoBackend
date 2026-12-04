package com.papeleria.service;

import com.papeleria.entity.IncidenciaProveedor;
import com.papeleria.entity.Producto;
import com.papeleria.entity.Proveedor;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.repository.ProductoRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final FileStorageService fileStorageService;
    private final ProductoRepository productoRepository;

    @Value("${spring.mail.username:}")
    private String remitente;

    public boolean enviar(String destinatario, String asunto, String cuerpo) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            if (remitente != null && !remitente.isBlank()) {
                mensaje.setFrom(remitente);
            }
            mensaje.setTo(destinatario);
            mensaje.setSubject(asunto);
            mensaje.setText(cuerpo);
            mailSender.send(mensaje);
            return true;
        } catch (MailException e) {
            log.error("No se pudo enviar el correo a {}: {}", destinatario, e.getMessage());
            return false;
        }
    }

    public boolean enviarConAdjunto(String destinatario, String asunto, String cuerpo, String nombreArchivo) {
        try {
            Path archivo = fileStorageService.resolverSeguro(nombreArchivo);
            if (!Files.exists(archivo)) {
                throw new ResourceNotFoundException("Archivo no encontrado: " + nombreArchivo);
            }
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            if (remitente != null && !remitente.isBlank()) {
                helper.setFrom(remitente);
            }
            helper.setTo(destinatario);
            helper.setSubject(asunto);
            helper.setText(cuerpo);
            helper.addAttachment(nombreArchivo, new FileSystemResource(archivo));
            mailSender.send(message);
            return true;
        } catch (MessagingException | MailException e) {
            log.error("No se pudo enviar el correo con adjunto a {}: {}", destinatario, e.getMessage());
            return false;
        }
    }

    public boolean enviarAlertaStockBajo(String destinatario) {
        List<Producto> productos = productoRepository.findProductosConStockBajo();
        if (productos.isEmpty()) {
            return enviar(destinatario, "Alerta de stock - Papelería",
                    "No hay productos con stock bajo en este momento.");
        }
        StringBuilder cuerpo = new StringBuilder("Productos con stock bajo:\n\n");
        for (Producto producto : productos) {
            cuerpo.append("- ").append(producto.getNombre())
                    .append(" | Código: ").append(producto.getCodigoBarras())
                    .append(" | Stock actual: ").append(producto.getStockActual())
                    .append(" | Stock mínimo: ").append(producto.getStockMinimo())
                    .append("\n");
        }
        return enviar(destinatario, "Alerta de stock bajo - Papelería", cuerpo.toString());
    }

    public boolean enviarIncidenciaProveedor(Proveedor proveedor, IncidenciaProveedor incidencia) {
        if (proveedor.getEmail() == null || proveedor.getEmail().isBlank()) {
            return false;
        }
        String cuerpo = "Estimado proveedor " + proveedor.getNombreEmpresa() + ",\n\n"
                + "Se ha registrado una incidencia asociada a su empresa:\n"
                + "Tipo de fallo: " + incidencia.getTipoFallo() + "\n"
                + "Severidad: " + incidencia.getSeveridad() + "\n"
                + "Descripción: " + incidencia.getDescripcion() + "\n"
                + "Fecha de reporte: " + incidencia.getFechaReporte() + "\n\n"
                + "Atentamente,\nPapelería";
        return enviar(proveedor.getEmail(), "Incidencia registrada - Papelería", cuerpo);
    }
}

package com.papeleria.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.mail.provider", havingValue = "smtp", matchIfMissing = true)
public class SmtpEmailSender implements EmailSender {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:}")
    private String remitente;

    @Override
    public boolean enviar(String destinatario, String asunto, String cuerpo, Path adjunto, String nombreAdjunto) {
        try {
            if (adjunto == null) {
                return enviarSimple(destinatario, asunto, cuerpo);
            }
            return enviarConAdjunto(destinatario, asunto, cuerpo, adjunto, nombreAdjunto);
        } catch (MessagingException | MailException e) {
            log.error("No se pudo enviar el correo SMTP a {}: {}", destinatario, e.getMessage());
            return false;
        }
    }

    private boolean enviarSimple(String destinatario, String asunto, String cuerpo) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        if (remitente != null && !remitente.isBlank()) {
            mensaje.setFrom(remitente);
        }
        mensaje.setTo(destinatario);
        mensaje.setSubject(asunto);
        mensaje.setText(cuerpo);
        mailSender.send(mensaje);
        return true;
    }

    private boolean enviarConAdjunto(String destinatario, String asunto, String cuerpo,
                                     Path adjunto, String nombreAdjunto) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        if (remitente != null && !remitente.isBlank()) {
            helper.setFrom(remitente);
        }
        helper.setTo(destinatario);
        helper.setSubject(asunto);
        helper.setText(cuerpo);
        String nombre = nombreAdjunto != null && !nombreAdjunto.isBlank()
                ? nombreAdjunto
                : adjunto.getFileName().toString();
        helper.addAttachment(nombre, new FileSystemResource(adjunto));
        mailSender.send(message);
        return true;
    }
}

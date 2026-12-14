package com.papeleria.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
@ConditionalOnProperty(name = "app.mail.provider", havingValue = "brevo")
public class BrevoEmailSender implements EmailSender {

    private static final String BREVO_URL = "https://api.brevo.com/v3/smtp/email";
    private static final long MAX_ADJUNTO_BYTES = 10L * 1024 * 1024;
    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(
            "xlsx", "xls", "ods", "docx", "docm", "doc", "csv", "pdf", "txt",
            "gif", "jpg", "jpeg", "png", "tif", "tiff", "rtf", "bmp", "cgm",
            "css", "shtml", "html", "htm", "zip", "xml", "ppt", "pptx", "tar",
            "ez", "ics", "mobi", "msg", "pub", "eps", "odt", "mp3", "m4a",
            "m4v", "wma", "ogg", "flac", "wav", "aif", "aifc", "aiff", "mp4",
            "mov", "avi", "mkv", "mpeg", "mpg", "wmv", "pkpass", "xlsm"
    );

    private final RestClient.Builder restClientBuilder;
    private final String apiKey;
    private final String remitente;
    private final String nombreRemitente;
    private RestClient restClient;

    public BrevoEmailSender(
            RestClient.Builder restClientBuilder,
            @Value("${app.mail.brevo-api-key:}") String apiKey,
            @Value("${app.mail.from:}") String remitente,
            @Value("${app.mail.from-name:Papelería}") String nombreRemitente) {
        this.restClientBuilder = restClientBuilder;
        this.apiKey = apiKey;
        this.remitente = remitente;
        this.nombreRemitente = nombreRemitente;
    }

    @PostConstruct
    void init() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("BREVO_API_KEY no está configurada");
        }
        if (remitente == null || remitente.isBlank()) {
            throw new IllegalStateException("MAIL_FROM no está configurado");
        }
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(15000);
        restClient = restClientBuilder
                .requestFactory(factory)
                .defaultHeader("api-key", apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public boolean enviar(String destinatario, String asunto, String cuerpo, Path adjunto, String nombreAdjunto) {
        try {
            Map<String, Object> payload = construirPayload(destinatario, asunto, cuerpo, adjunto, nombreAdjunto);
            if (payload == null) {
                return false;
            }
            restClient.post()
                    .uri(BREVO_URL)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (RestClientResponseException e) {
            log.error("Brevo rechazó el correo a {}: {} {}", destinatario, e.getStatusCode(), e.getResponseBodyAsString());
            return false;
        } catch (RestClientException e) {
            log.error("No se pudo conectar con Brevo para enviar a {}: {}", destinatario, e.getMessage());
            return false;
        } catch (IOException e) {
            log.error("No se pudo leer el adjunto para el correo a {}: {}", destinatario, e.getMessage());
            return false;
        }
    }

    private Map<String, Object> construirPayload(String destinatario, String asunto, String cuerpo,
                                                  Path adjunto, String nombreAdjunto) throws IOException {
        Map<String, Object> sender = new LinkedHashMap<>();
        sender.put("name", nombreRemitente);
        sender.put("email", remitente);

        Map<String, Object> to = new LinkedHashMap<>();
        to.put("email", destinatario);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sender", sender);
        payload.put("to", List.of(to));
        payload.put("subject", asunto);
        payload.put("textContent", cuerpo);

        if (adjunto == null) {
            return payload;
        }
        if (!Files.isRegularFile(adjunto)) {
            log.error("Adjunto no encontrado: {}", adjunto);
            return null;
        }
        long tamanio = Files.size(adjunto);
        if (tamanio > MAX_ADJUNTO_BYTES) {
            log.error("Adjunto demasiado grande para Brevo: {} bytes", tamanio);
            return null;
        }
        String nombre = nombreAdjunto != null && !nombreAdjunto.isBlank()
                ? nombreAdjunto
                : adjunto.getFileName().toString();
        if (!extensionPermitida(nombre)) {
            log.error("Extensión de adjunto no permitida por Brevo: {}", nombre);
            return null;
        }

        Map<String, Object> attachment = new LinkedHashMap<>();
        attachment.put("name", nombre);
        attachment.put("content", Base64.getEncoder().encodeToString(Files.readAllBytes(adjunto)));
        payload.put("attachment", List.of(attachment));
        return payload;
    }

    private boolean extensionPermitida(String nombre) {
        int punto = nombre.lastIndexOf('.');
        if (punto < 0 || punto == nombre.length() - 1) {
            return false;
        }
        String extension = nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
        return EXTENSIONES_PERMITIDAS.contains(extension);
    }
}

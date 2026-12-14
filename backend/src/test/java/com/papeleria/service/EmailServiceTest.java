package com.papeleria.service;

import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private EmailSender emailSender;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private EmailService emailService;

    @Test
    void enviaCorreoSimple() {
        when(emailSender.enviar("destino@ejemplo.com", "Asunto", "Cuerpo", null, null)).thenReturn(true);

        assertTrue(emailService.enviar("destino@ejemplo.com", "Asunto", "Cuerpo"));

        verify(emailSender).enviar("destino@ejemplo.com", "Asunto", "Cuerpo", null, null);
    }

    @Test
    void enviaCorreoConAdjuntoExistente() throws Exception {
        Path archivo = Files.createTempFile("adjunto-", ".pdf");
        try {
            when(fileStorageService.resolverSeguro("adjunto.pdf")).thenReturn(archivo);
            when(emailSender.enviar("destino@ejemplo.com", "Asunto", "Cuerpo", archivo, "adjunto.pdf"))
                    .thenReturn(true);

            assertTrue(emailService.enviarConAdjunto("destino@ejemplo.com", "Asunto", "Cuerpo", "adjunto.pdf"));

            verify(emailSender).enviar("destino@ejemplo.com", "Asunto", "Cuerpo", archivo, "adjunto.pdf");
        } finally {
            Files.deleteIfExists(archivo);
        }
    }

    @Test
    void fallaSiElAdjuntoNoExiste() {
        Path archivo = Path.of("no-existe-" + UUID.randomUUID() + ".pdf");
        when(fileStorageService.resolverSeguro("no-existe.pdf")).thenReturn(archivo);

        assertThrows(ResourceNotFoundException.class,
                () -> emailService.enviarConAdjunto("destino@ejemplo.com", "Asunto", "Cuerpo", "no-existe.pdf"));

        verifyNoInteractions(emailSender);
    }
}

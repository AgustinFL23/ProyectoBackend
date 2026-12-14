package com.papeleria.service;

import java.nio.file.Path;

public interface EmailSender {

    boolean enviar(String destinatario, String asunto, String cuerpo, Path adjunto, String nombreAdjunto);
}

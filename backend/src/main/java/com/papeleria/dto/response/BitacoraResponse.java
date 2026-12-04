package com.papeleria.dto.response;

import java.time.LocalDateTime;

public record BitacoraResponse(
        Integer idBitacora,
        Integer idEmpleado,
        String emailEmpleado,
        String accion,
        String descripcion,
        String metodo,
        String ruta,
        Integer estado,
        String ip,
        Boolean exito,
        LocalDateTime fechaHora
) {
}

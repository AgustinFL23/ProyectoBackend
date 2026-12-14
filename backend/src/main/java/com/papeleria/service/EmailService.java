package com.papeleria.service;

import com.papeleria.entity.IncidenciaProveedor;
import com.papeleria.entity.Producto;
import com.papeleria.entity.Proveedor;
import com.papeleria.exception.ResourceNotFoundException;
import com.papeleria.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final EmailSender emailSender;
    private final FileStorageService fileStorageService;
    private final ProductoRepository productoRepository;

    public boolean enviar(String destinatario, String asunto, String cuerpo) {
        return emailSender.enviar(destinatario, asunto, cuerpo, null, null);
    }

    public boolean enviarConAdjunto(String destinatario, String asunto, String cuerpo, String nombreArchivo) {
        Path archivo = fileStorageService.resolverSeguro(nombreArchivo);
        if (!Files.exists(archivo)) {
            throw new ResourceNotFoundException("Archivo no encontrado: " + nombreArchivo);
        }
        return emailSender.enviar(destinatario, asunto, cuerpo, archivo, nombreArchivo);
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

package com.papeleria.service;

import com.papeleria.dto.response.DetalleVentaResponse;
import com.papeleria.dto.response.VentaResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComprobanteVentaPdfService {

    private static final float MARGIN = 48;
    private static final float PAGE_WIDTH = PDRectangle.LETTER.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.LETTER.getHeight();
    private static final float BOTTOM_LIMIT = 72;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final VentaService ventaService;

    public ComprobanteVentaPdfService(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    public byte[] generar(Integer idVenta) {
        VentaResponse venta = ventaService.obtener(idVenta);
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDPage page = new PDPage(PDRectangle.LETTER);
            document.addPage(page);
            float y = dibujarEncabezado(document, page, venta, bold, regular);

            for (DetalleVentaResponse detalle : venta.detalles()) {
                List<String> nombreLineas = envolver(detalle.nombreProducto(), regular, 10,
                        PAGE_WIDTH - 2 * MARGIN);
                float alturaRenglon = nombreLineas.size() * 12 + 22;
                if (y - alturaRenglon < BOTTOM_LIMIT + 52) {
                    page = new PDPage(PDRectangle.LETTER);
                    document.addPage(page);
                    y = dibujarEncabezado(document, page, venta, bold, regular);
                }
                try (PDPageContentStream stream = new PDPageContentStream(document, page,
                        PDPageContentStream.AppendMode.APPEND, true)) {
                    float lineaY = y;
                    for (String linea : nombreLineas) {
                        escribir(stream, regular, 10, MARGIN, lineaY, linea);
                        lineaY -= 12;
                    }
                    escribir(stream, regular, 9, MARGIN + 12, lineaY - 2,
                            detalle.cantidad() + " x " + dinero(detalle.precioVentaUnitario())
                                    + "     Subtotal: " + dinero(detalle.subtotal()));
                    stream.moveTo(MARGIN, lineaY - 10);
                    stream.lineTo(PAGE_WIDTH - MARGIN, lineaY - 10);
                    stream.stroke();
                }
                y -= alturaRenglon;
            }

            if (y < BOTTOM_LIMIT + 36) {
                page = new PDPage(PDRectangle.LETTER);
                document.addPage(page);
                y = PAGE_HEIGHT - MARGIN;
            }
            try (PDPageContentStream stream = new PDPageContentStream(document, page,
                    PDPageContentStream.AppendMode.APPEND, true)) {
                stream.moveTo(MARGIN, y - 8);
                stream.lineTo(PAGE_WIDTH - MARGIN, y - 8);
                stream.stroke();
                escribir(stream, bold, 14, MARGIN, y - 32, "TOTAL: " + dinero(venta.total()));
                escribir(stream, regular, 9, MARGIN, y - 52,
                        "Comprobante informativo; no es una factura CFDI.");
            }

            document.save(output);
            return output.toByteArray();
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("No se pudo generar el comprobante PDF", e);
        }
    }

    private float dibujarEncabezado(PDDocument document, PDPage page, VentaResponse venta,
                                    PDType1Font bold, PDType1Font regular) throws IOException {
        float y = PAGE_HEIGHT - MARGIN;
        try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
            escribir(stream, bold, 18, MARGIN, y, "PAPELERÍA");
            escribir(stream, bold, 12, MARGIN, y - 24, "COMPROBANTE DE VENTA #" + venta.idVenta());
            escribir(stream, regular, 10, MARGIN, y - 43, "Fecha: " + venta.fechaHora().format(DATE_FORMAT));
            escribir(stream, regular, 10, MARGIN, y - 59, "Sesión de caja: #" + venta.idSesion());
            stream.moveTo(MARGIN, y - 72);
            stream.lineTo(PAGE_WIDTH - MARGIN, y - 72);
            stream.stroke();
            escribir(stream, bold, 10, MARGIN, y - 91, "ARTÍCULO");
            escribir(stream, bold, 10, PAGE_WIDTH - MARGIN - 90, y - 91, "IMPORTE");
            stream.moveTo(MARGIN, y - 99);
            stream.lineTo(PAGE_WIDTH - MARGIN, y - 99);
            stream.stroke();
        }
        return y - 117;
    }

    private void escribir(PDPageContentStream stream, PDType1Font font, float size,
                          float x, float y, String texto) throws IOException {
        stream.beginText();
        stream.setFont(font, size);
        stream.newLineAtOffset(x, y);
        stream.showText(textoSeguro(texto, font));
        stream.endText();
    }

    private List<String> envolver(String texto, PDType1Font font, float size, float anchoMaximo) throws IOException {
        List<String> lineas = new ArrayList<>();
        StringBuilder linea = new StringBuilder();
        for (String palabra : (texto == null ? "" : texto).split("\\s+")) {
            String candidata = linea.isEmpty() ? palabra : linea + " " + palabra;
            if (!linea.isEmpty() && font.getStringWidth(candidata) * size / 1000 > anchoMaximo) {
                lineas.add(textoSeguro(linea.toString(), font));
                linea.setLength(0);
                linea.append(palabra);
            } else {
                if (!linea.isEmpty()) linea.append(' ');
                linea.append(palabra);
            }
        }
        if (!linea.isEmpty()) lineas.add(textoSeguro(linea.toString(), font));
        return lineas.isEmpty() ? List.of("") : lineas;
    }

    private String textoSeguro(String texto, PDType1Font font) throws IOException {
        if (texto == null || texto.isEmpty()) return "";
        StringBuilder resultado = new StringBuilder();
        for (int indice = 0; indice < texto.length();) {
            int codigo = texto.codePointAt(indice);
            String caracter = new String(Character.toChars(codigo));
            try {
                font.encode(caracter);
                resultado.append(caracter);
            } catch (IOException | IllegalArgumentException ex) {
                resultado.append('?');
            }
            indice += Character.charCount(codigo);
        }
        return resultado.toString();
    }

    private String dinero(BigDecimal cantidad) {
        return "MXN $" + cantidad.setScale(2).toPlainString();
    }
}

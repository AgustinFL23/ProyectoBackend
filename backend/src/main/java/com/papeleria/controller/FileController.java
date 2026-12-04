package com.papeleria.controller;

import com.papeleria.dto.response.FileResponse;
import com.papeleria.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
@Tag(name = "Archivos", description = "Subida, descarga y eliminación de archivos")
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir un archivo")
    public ResponseEntity<FileResponse> subir(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fileStorageService.guardar(file));
    }

    @GetMapping
    @Operation(summary = "Listar archivos almacenados")
    public List<FileResponse> listar() {
        return fileStorageService.listar();
    }

    @GetMapping("/{nombre}")
    @Operation(summary = "Descargar un archivo")
    public ResponseEntity<Resource> descargar(@PathVariable String nombre) {
        Resource resource = fileStorageService.cargar(nombre);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        try {
            String contentType = Files.probeContentType(fileStorageService.resolverSeguro(nombre));
            if (contentType != null) {
                mediaType = MediaType.parseMediaType(contentType);
            }
        } catch (IOException ignored) {
            // Se usa application/octet-stream como tipo por defecto
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{nombre}")
    @Operation(summary = "Eliminar un archivo")
    public ResponseEntity<Void> eliminar(@PathVariable String nombre) {
        fileStorageService.eliminar(nombre);
        return ResponseEntity.noContent().build();
    }
}

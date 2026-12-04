package com.papeleria.service;

import com.papeleria.dto.response.FileResponse;
import com.papeleria.exception.FileStorageException;
import com.papeleria.exception.ResourceNotFoundException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class FileStorageService {

    private final Path root;

    public FileStorageService(@Value("${file.upload-dir:uploads}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new FileStorageException("No se pudo crear el directorio de archivos", e);
        }
    }

    public FileResponse guardar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("El archivo está vacío");
        }
        String original = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        if (original.contains("..")) {
            throw new FileStorageException("Nombre de archivo inválido: " + original);
        }
        String extension = "";
        int punto = original.lastIndexOf('.');
        if (punto >= 0) {
            extension = original.substring(punto);
        }
        String nombre = UUID.randomUUID().toString().replace("-", "") + extension;
        try {
            Path destino = root.resolve(nombre).normalize();
            if (!destino.startsWith(root)) {
                throw new FileStorageException("No se puede almacenar el archivo fuera del directorio");
            }
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return new FileResponse(nombre, "/api/files/" + nombre, file.getSize(), file.getContentType());
        } catch (IOException e) {
            throw new FileStorageException("No se pudo almacenar el archivo " + original, e);
        }
    }

    public Resource cargar(String nombre) {
        Path archivo = resolverSeguro(nombre);
        try {
            Resource resource = new UrlResource(archivo.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new ResourceNotFoundException("Archivo no encontrado: " + nombre);
        } catch (MalformedURLException e) {
            throw new FileStorageException("No se pudo leer el archivo " + nombre, e);
        }
    }

    public void eliminar(String nombre) {
        Path archivo = resolverSeguro(nombre);
        try {
            if (!Files.deleteIfExists(archivo)) {
                throw new ResourceNotFoundException("Archivo no encontrado: " + nombre);
            }
        } catch (IOException e) {
            throw new FileStorageException("No se pudo eliminar el archivo " + nombre, e);
        }
    }

    public List<FileResponse> listar() {
        try (Stream<Path> stream = Files.list(root)) {
            return stream.filter(Files::isRegularFile)
                    .map(this::toFileResponse)
                    .toList();
        } catch (IOException e) {
            throw new FileStorageException("No se pudo listar los archivos", e);
        }
    }

    public Path resolverSeguro(String nombre) {
        if (nombre == null || nombre.isBlank()
                || nombre.contains("..") || nombre.contains("/") || nombre.contains("\\")) {
            throw new FileStorageException("Nombre de archivo inválido: " + nombre);
        }
        Path archivo = root.resolve(nombre).normalize();
        if (!archivo.startsWith(root)) {
            throw new FileStorageException("No se puede acceder fuera del directorio de archivos");
        }
        return archivo;
    }

    private FileResponse toFileResponse(Path archivo) {
        try {
            return new FileResponse(
                    archivo.getFileName().toString(),
                    "/api/files/" + archivo.getFileName(),
                    Files.size(archivo),
                    Files.probeContentType(archivo)
            );
        } catch (IOException e) {
            throw new FileStorageException("No se pudo leer el archivo " + archivo.getFileName(), e);
        }
    }
}

package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * Subida real de imágenes (fotos de la galería del teléfono).
 * El archivo se guarda en la carpeta "uploads/" del backend y en la base queda solo la URL,
 * que el backend publica en http://&lt;servidor&gt;:8080/uploads/...
 */
@Service
public class ImagenService {

    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");

    private final Path carpeta;

    public ImagenService(@Value("${app.uploads.dir:uploads}") String carpeta) {
        this.carpeta = Paths.get(carpeta).toAbsolutePath().normalize();
    }

    public Path carpeta() {
        return carpeta;
    }

    /** Guarda la imagen y devuelve su URL pública. */
    public String guardar(MultipartFile archivo, String subcarpeta) {
        if (archivo == null || archivo.isEmpty()) throw new BusinessException("Debe adjuntar una imagen");
        String extension = EXTENSIONES.get(archivo.getContentType());
        if (extension == null) throw new BusinessException("Formato no permitido: use JPG, PNG o WEBP");
        String nombre = UUID.randomUUID() + extension;
        try (InputStream in = archivo.getInputStream()) {
            Path destino = carpeta.resolve(subcarpeta);
            Files.createDirectories(destino);
            Files.copy(in, destino.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException("No se pudo guardar la imagen: " + e.getMessage());
        }
        // Se arma con el host de la petición: desde el emulador queda http://10.0.2.2:8080/uploads/...
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/").path(subcarpeta).path("/").path(nombre).toUriString();
    }
}

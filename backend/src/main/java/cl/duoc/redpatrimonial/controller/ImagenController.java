package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.service.ImagenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/** Subida de una imagen suelta (ej: la imagen de un evento). Devuelve la URL para guardarla en el formulario. */
@RestController
@RequestMapping("/api/imagenes")
@RequiredArgsConstructor
public class ImagenController {

    private final ImagenService imagenService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> subir(@RequestPart("archivo") MultipartFile archivo) {
        return Map.of("url", imagenService.guardar(archivo, "eventos"));
    }
}

package backend.karinitos.controller;

import backend.karinitos.dto.categorias.CategoriaResponseDTO;
import backend.karinitos.service.CategoriaImagenService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/categorias/{id}/imagen")
@RequiredArgsConstructor
public class CategoriaImagenController {

    private final CategoriaImagenService service;

    // ==========================================
    // SUBIR O REEMPLAZAR IMAGEN
    // ==========================================

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CategoriaResponseDTO subir(
            @PathVariable("id") Long id,
            @RequestParam("archivo") MultipartFile archivo) {

        return service.subir(id, archivo);
    }

    // ==========================================
    // ELIMINAR IMAGEN
    // ==========================================

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("id") Long id) {

        service.eliminar(id);
    }

    // ==========================================
    // MANEJO DE ERRORES
    // ==========================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> errorImagen(ResponseStatusException ex) {

        return ResponseEntity.status(ex.getStatusCode()).body(
                Map.of(
                        "status", ex.getStatusCode().value(),
                        "message", ex.getReason()
                )
        );
    }
}
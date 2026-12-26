package backend.karinitos.controller;

import backend.karinitos.dto.imagenes.ImagenDTO;
import backend.karinitos.service.ImagenProductoService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ImagenProductoController {

    private final ImagenProductoService service;

    // 1. Subir una o varias imágenes

    @PostMapping(
        value = "/productos/{id}/imagenes",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public List<ImagenDTO> subir(
            @PathVariable("id") Long id,
            @RequestParam("archivos") List<MultipartFile> archivos,
            @RequestParam(value = "idValor", required = false) Long valor,
            @RequestParam(value = "textoAlternativo", required = false) String texto) {

        return service.subir(
                id,
                archivos,
                new ImagenDTO.Info(texto, valor)
        );
    }

    // 2. Listar imágenes por producto

    @GetMapping("/productos/{id}/imagenes")
    public List<ImagenDTO> listar(
            @PathVariable("id") Long id) {

        return service.listar(id);
    }

    // 3. Reemplazar imagen

    @PutMapping(
        value = "/imagenes/{id}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ImagenDTO reemplazar(
            @PathVariable("id") Long id,
            @RequestParam("archivo") List<MultipartFile> archivos) {

        if (archivos.size() != 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Envía un solo archivo"
            );
        }

        return service.reemplazar(id, archivos.getFirst());
    }

    // 4. Establecer imagen principal

    @PatchMapping("/imagenes/{id}/principal")
    public List<ImagenDTO> principal(
            @PathVariable("id") Long id) {

        return service.principal(id);
    }

    // 5. Modificar información

    @PatchMapping("/imagenes/{id}/informacion")
    public ImagenDTO informacion(
            @PathVariable("id") Long id,
            @Valid @RequestBody ImagenDTO.Info info) {

        return service.informacion(id, info);
    }

    // 6. Ordenar galería

    @PatchMapping("/productos/{id}/imagenes/orden")
    public List<ImagenDTO> ordenar(
            @PathVariable("id") Long id,
            @Valid @RequestBody ImagenDTO.Orden orden) {

        return service.ordenar(id, orden.ids());
    }

    // 7. Eliminar imagen

    @DeleteMapping("/imagenes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(
            @PathVariable("id") Long id) {

        service.eliminar(id);
    }

    // Manejo de errores de imágenes

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> error(ResponseStatusException ex) {

        return ResponseEntity.status(ex.getStatusCode())
                .body(Map.of(
                        "status", ex.getStatusCode().value(),
                        "message", ex.getReason()
                ));
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        HttpMessageNotReadableException.class
    })
    public Map<String, Object> invalido() {

        return Map.of(
                "status", 400,
                "message", "Revisa los identificadores y los campos del JSON"
        );
    }
}

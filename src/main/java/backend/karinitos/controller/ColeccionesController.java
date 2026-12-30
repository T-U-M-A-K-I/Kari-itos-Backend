package backend.karinitos.controller;

import backend.karinitos.dto.colecciones.ColeccionDTO;
import backend.karinitos.dto.colecciones.ColeccionDTO.*;
import backend.karinitos.dto.productos.*;
import backend.karinitos.service.ColeccionesService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ColeccionesController {

    private final ColeccionesService servicio;

    // 1. Registrar colección
    @PostMapping("/colecciones")
    @ResponseStatus(HttpStatus.CREATED)
    public ColeccionDTO crear(@Valid @RequestBody Datos dto) {

        return servicio.crear(dto);
    }

    // 2. Listar colecciones
    @GetMapping("/colecciones")
    public PaginaDTO<ColeccionDTO> listar(
            @Valid @ModelAttribute ConsultaProductosDTO q,
            @RequestParam(required = false) Boolean activo,
            @RequestParam(required = false) Boolean destacada) {

        return servicio.listar(q, activo, destacada);
    }

    // 3. Obtener colección por ID
    @GetMapping("/colecciones/{id}")
    public Detalle detalle(@PathVariable Long id) {

        return servicio.detalle(id);
    }

    // 4. Modificar colección
    @PutMapping("/colecciones/{id}")
    public ColeccionDTO editar(
            @PathVariable Long id,
            @Valid @RequestBody Datos dto) {

        return servicio.editar(id, dto);
    }

    // 5. Activar o desactivar
    @PatchMapping("/colecciones/{id}/estado")
    public ColeccionDTO estado(
            @PathVariable Long id,
            @Valid @RequestBody Estado dto) {

        return servicio.estado(id, dto.activo());
    }

    // 6. Agregar productos
    @PostMapping("/colecciones/{id}/productos")
    public Detalle agregar(
            @PathVariable Long id,
            @Valid @RequestBody Productos dto) {

        return servicio.agregar(id, dto);
    }

    // 7. Ordenar productos
    @PutMapping("/colecciones/{id}/productos/orden")
    public Detalle ordenar(
            @PathVariable Long id,
            @Valid @RequestBody Productos dto) {

        return servicio.ordenar(id, dto);
    }

    // 8. Retirar producto
    @DeleteMapping("/colecciones/{id}/productos/{idProducto}")
    public Detalle retirar(
            @PathVariable Long id,
            @PathVariable Long idProducto) {

        return servicio.retirar(id, idProducto);
    }

    // 9. Subir o reemplazar imagen
    @PutMapping(
            value = "/colecciones/{id}/imagen",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ColeccionDTO subir(
            @PathVariable Long id,
            @RequestParam("archivo") List<MultipartFile> archivos) {

        if (archivos.size() != 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Envía una sola imagen");
        }

        return servicio.subir(id, archivos.getFirst());
    }

    // 10. Eliminar imagen
    @DeleteMapping("/colecciones/{id}/imagen")
    public ColeccionDTO quitarImagen(@PathVariable Long id) {

        return servicio.quitarImagen(id);
    }

    // 11. Listado público
    @GetMapping("/public/colecciones")
    public PaginaDTO<ColeccionDTO> publicas(
            @Valid @ModelAttribute ConsultaProductosDTO q,
            @RequestParam(required = false) Boolean destacada) {

        return servicio.listar(q, true, destacada);
    }

    // 12. Detalle público
    @GetMapping("/public/colecciones/{slug}")
    public Publica publica(
            @PathVariable String slug,
            @Valid @ModelAttribute ConsultaProductosDTO q) {

        return servicio.publica(slug, q);
    }

    // Control de duplicados
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> duplicado() {

        return Map.of(
                "status", 409,
                "message", "Revisa el nombre, el slug o la asociación repetida"
        );
    }

    // Control de parámetros inválidos
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> invalido() {

        return Map.of(
                "status", 400,
                "message", "Revisa los parámetros y el JSON"
        );
    }

    // Control de errores HTTP
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> error(ResponseStatusException e) {

        return ResponseEntity.status(e.getStatusCode()).body(
                Map.of(
                        "status", e.getStatusCode().value(),
                        "message", String.valueOf(e.getReason())
                )
        );
    }
}
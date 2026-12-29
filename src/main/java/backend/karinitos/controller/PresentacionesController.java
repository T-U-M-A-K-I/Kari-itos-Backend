package backend.karinitos.controller;

import backend.karinitos.dto.presentaciones.*;
import backend.karinitos.dto.productos.PaginaDTO;
import backend.karinitos.exception.PresentacionInvalidaException;
import backend.karinitos.service.PresentacionesService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.*;

@RestController
@RequestMapping("/api/presentaciones")
@RequiredArgsConstructor
public class PresentacionesController {

    private final PresentacionesService service;

    // 1. Registrar presentación

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PresentacionResponseDTO registrar(
            @Valid @RequestBody PresentacionRegistroDTO dto) {

        return service.registrar(dto);
    }

    // 2. Registrar presentaciones por lote

    @PostMapping("/lote")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PresentacionResponseDTO> lote(
            @Valid @RequestBody PresentacionLoteDTO dto) {

        return service.registrarLote(dto);
    }

    // 3. Listar presentaciones

    @GetMapping
    public PaginaDTO<PresentacionResponseDTO> listar(
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            @RequestParam(name = "tamano", defaultValue = "20") int tamano) {

        return service.listar(pagina, tamano);
    }

    // 4. Buscar presentación por ID

    @GetMapping("/{id}")
    public PresentacionResponseDTO detalle(
            @PathVariable("id") Long id) {

        return service.buscarPorId(id);
    }

    // 5. Listar presentaciones de un producto

    @GetMapping("/producto/{id}")
    public List<PresentacionResponseDTO> porProducto(
            @PathVariable("id") Long id) {

        return service.porProducto(id);
    }

    // 6. Buscar por SKU

    @GetMapping("/codigo/{codigo}")
    public PresentacionResponseDTO porCodigo(
            @PathVariable("codigo") String codigo) {

        return service.porCodigo(codigo);
    }

    // 7. Buscar por código de barras

    @GetMapping("/barras/{codigo}")
    public PresentacionResponseDTO porBarras(
            @PathVariable("codigo") String codigo) {

        return service.porBarras(codigo);
    }

    // 8. Modificar presentación

    @PutMapping("/{id}")
    public PresentacionResponseDTO actualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody PresentacionRegistroDTO dto) {

        return service.actualizar(id, dto);
    }

    // 9. Cambiar estado

    @PatchMapping("/{id}/estado")
    public PresentacionResponseDTO estado(
            @PathVariable("id") Long id,
            @Valid @RequestBody PresentacionEstadoDTO dto) {

        return service.cambiarEstado(id, dto);
    }

    // 10. Cambiar precio

    @PatchMapping("/{id}/precio")
    public PresentacionResponseDTO precio(
            @PathVariable("id") Long id,
            @Valid @RequestBody PresentacionPrecioDTO dto) {

        return service.cambiarPrecio(id, dto);
    }

    // Manejo de solicitudes incorrectas

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
            PresentacionInvalidaException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public Map<String, Object> invalido(Exception ex) {

        String mensaje = ex instanceof PresentacionInvalidaException
                ? ex.getMessage()
                : "Revisa la ruta y el JSON";

        return Map.of(
                "status", 400,
                "message", mensaje);
    }

    // Manejo de restricciones de integridad

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Map<String, Object> conflicto(
            DataIntegrityViolationException ex) {

        if (String.valueOf(
                ex.getMostSpecificCause().getMessage()).contains("ks_precio_promocion")) {

            return Map.of(
                    "status", 409,
                    "message",
                    "El precio entra en conflicto con una promoción vigente o programada");
        }

        return Map.of(
                "status", 409,
                "message",
                "Revisa el SKU, el código de barras y el nombre de la presentación");
    }
}
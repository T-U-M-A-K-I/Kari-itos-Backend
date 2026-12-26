package backend.karinitos.controller;

import backend.karinitos.dto.atributos.*;
import backend.karinitos.exception.AtributoInvalidoException;
import backend.karinitos.service.AtributosService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/atributos")
@RequiredArgsConstructor
public class AtributosController {

    private final AtributosService service;

    // 1. Registrar atributo con sus valores

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AtributoResponseDTO registrar(
            @Valid @RequestBody AtributoRegistroDTO dto) {

        return service.registrar(dto);
    }

    // 2. Listar atributos

    @GetMapping
    public List<AtributoResponseDTO> listar(
            @RequestParam(name = "soloActivos", defaultValue = "false")
            boolean soloActivos) {

        return service.listar(soloActivos);
    }

    // 3. Consultar atributo por ID

    @GetMapping("/{id}")
    public AtributoResponseDTO buscarPorId(
            @PathVariable("id") Long id) {

        return service.buscarPorId(id);
    }

    // 4. Modificar atributo

    @PutMapping("/{id}")
    public AtributoResponseDTO actualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody AtributoUpdateDTO dto) {

        return service.actualizar(id, dto);
    }

    // 5. Activar o desactivar atributo

    @PatchMapping("/{id}/estado")
    public AtributoResponseDTO cambiarEstado(
            @PathVariable("id") Long id,
            @Valid @RequestBody AtributoEstadoDTO dto) {

        return service.cambiarEstado(id, dto);
    }

    // 6. Agregar valores

    @PostMapping("/{id}/valores")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ValorResponseDTO> agregarValores(
            @PathVariable("id") Long id,
            @Valid @RequestBody ValoresRegistroDTO dto) {

        return service.agregarValores(id, dto);
    }

    // 7. Listar valores de un atributo

    @GetMapping("/{id}/valores")
    public List<ValorResponseDTO> listarValores(
            @PathVariable("id") Long id,
            @RequestParam(name = "soloActivos", defaultValue = "false")
            boolean soloActivos) {

        return service.listarValores(id, soloActivos);
    }

    // 8. Modificar valor

    @PutMapping("/{id}/valores/{idValor}")
    public ValorResponseDTO actualizarValor(
            @PathVariable("id") Long id,
            @PathVariable("idValor") Long idValor,
            @Valid @RequestBody ValorUpdateDTO dto) {

        return service.actualizarValor(id, idValor, dto);
    }

    // 9. Activar o desactivar valor

    @PatchMapping("/{id}/valores/{idValor}/estado")
    public ValorResponseDTO cambiarEstadoValor(
            @PathVariable("id") Long id,
            @PathVariable("idValor") Long idValor,
            @Valid @RequestBody AtributoEstadoDTO dto) {

        return service.cambiarEstadoValor(id, idValor, dto);
    }

    // Control de errores específicos

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
        AtributoInvalidoException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public Map<String, Object> invalido(Exception ex) {

        String mensaje = ex instanceof AtributoInvalidoException
                ? ex.getMessage()
                : "Verifica la ruta, los parámetros y el JSON";

        return Map.of(
                "status", 400,
                "error", "Bad Request",
                "message", mensaje
        );
    }
}

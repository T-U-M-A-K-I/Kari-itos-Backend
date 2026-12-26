package backend.karinitos.controller;

import backend.karinitos.dto.categorias.*;
import backend.karinitos.exception.CategoriaInvalidaException;
import backend.karinitos.service.CategoriasService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriasController {

    private final CategoriasService service;

    // ==========================================
    // LISTAR TODAS LAS CATEGORÍAS
    // ==========================================

    @GetMapping
    public List<CategoriaResponseDTO> listar() {

        return service.listar();
    }

    // ==========================================
    // BUSCAR CATEGORÍA POR ID
    // ==========================================

    @GetMapping("/{id}")
    public CategoriaResponseDTO buscarPorId(
            @PathVariable("id") Long id) {

        return service.buscarPorId(id);
    }

    // ==========================================
    // REGISTRAR CATEGORÍA
    // ==========================================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponseDTO registrar(
            @Valid @RequestBody CategoriaRegistroDTO dto) {

        return service.registrar(dto);
    }

    // ==========================================
    // ACTUALIZAR CATEGORÍA
    // ==========================================

    @PutMapping("/{id}")
    public CategoriaResponseDTO actualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody CategoriaUpdateDTO dto) {

        return service.actualizar(id, dto);
    }

    // ==========================================
    // CAMBIAR ESTADO
    // ==========================================

    @PatchMapping("/{id}/estado")
    public CategoriaResponseDTO cambiarEstado(
            @PathVariable("id") Long id,
            @Valid @RequestBody CategoriaEstadoDTO dto) {

        return service.cambiarEstado(id, dto);
    }

    // ==========================================
    // CAMBIAR ORDEN
    // ==========================================

    @PatchMapping("/{id}/orden")
    public CategoriaResponseDTO cambiarOrden(
            @PathVariable("id") Long id,
            @Valid @RequestBody CategoriaOrdenDTO dto) {

        return service.cambiarOrden(id, dto);
    }

    // ==========================================
    // MANEJO DE DATOS INVÁLIDOS
    // ==========================================

    @ExceptionHandler(CategoriaInvalidaException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> datosInvalidos(
            CategoriaInvalidaException ex) {

        return Map.of(
                "status", 400,
                "error", "Bad Request",
                "message", ex.getMessage()
        );
    }
} 

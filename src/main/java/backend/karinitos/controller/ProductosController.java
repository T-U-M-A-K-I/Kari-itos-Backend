package backend.karinitos.controller;

import backend.karinitos.dto.productos.*;
import backend.karinitos.service.ProductosService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductosController {

    private final ProductosService service;

    // 1. Registrar producto

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponseDTO registrar(
            @Valid @RequestBody ProductoRegistroDTO dto) {

        return service.registrar(dto);
    }

    // 2. Listar y buscar productos

    @GetMapping
    public PaginaDTO<ProductoResponseDTO> listar(
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return service.listar(consulta);
    }

    // 3. Consultar producto por ID

    @GetMapping("/{id}")
    public ProductoResponseDTO buscarPorId(
            @PathVariable("id") Long id) {

        return service.buscarPorId(id);
    }

    // 4. Modificar producto

    @PutMapping("/{id}")
    public ProductoResponseDTO actualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductoUpdateDTO dto) {

        return service.actualizar(id, dto);
    }

    // 5. Activar o desactivar producto

    @PatchMapping("/{id}/estado")
    public ProductoResponseDTO estado(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductoEstadoDTO dto) {

        return service.cambiarEstado(id, dto);
    }

    // 6. Cambiar producto destacado

    @PatchMapping("/{id}/destacado")
    public ProductoResponseDTO destacado(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductoDestacadoDTO dto) {

        return service.cambiarDestacado(id, dto);
    }
}
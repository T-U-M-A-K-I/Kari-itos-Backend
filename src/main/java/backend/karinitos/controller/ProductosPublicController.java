package backend.karinitos.controller;

import backend.karinitos.dto.productos.*;
import backend.karinitos.service.ProductosService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/productos")
@RequiredArgsConstructor
public class ProductosPublicController {

    private final ProductosService service;

    // 1. Catálogo público

    @GetMapping
    public PaginaDTO<ProductoPublicoDTO> listar(
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return service.catalogo(consulta, false, null);
    }

    // 2. Productos destacados

    @GetMapping("/destacados")
    public PaginaDTO<ProductoPublicoDTO> destacados(
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return service.catalogo(consulta, true, null);
    }

    // 3. Productos por categoría

    @GetMapping("/categoria/{slug}")
    public PaginaDTO<ProductoPublicoDTO> porCategoria(
            @PathVariable("slug") String slug,
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return service.catalogo(consulta, false, slug);
    }

    // 4. Detalle de producto

    @GetMapping("/{slug}")
    public ProductoPublicoDTO detalle(
            @PathVariable("slug") String slug) {

        return service.buscarPorSlug(slug);
    }
}
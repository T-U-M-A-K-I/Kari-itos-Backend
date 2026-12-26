package backend.karinitos.controller;

import backend.karinitos.dto.productos.*;
import backend.karinitos.dto.presentaciones.ProductoDetalleDTO;
import backend.karinitos.service.ProductosService;
import backend.karinitos.service.PresentacionesService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/productos")
@RequiredArgsConstructor
public class ProductosPublicController {

    private final ProductosService service;
    private final PresentacionesService presentaciones;

    // 1. Listar catálogo público

    @GetMapping
    public PaginaDTO<ProductoPublicoDTO> listar(
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return service.catalogo(consulta, false, null);
    }

    // 2. Listar productos destacados

    @GetMapping("/destacados")
    public PaginaDTO<ProductoPublicoDTO> destacados(
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return service.catalogo(consulta, true, null);
    }

    // 3. Listar productos por categoría

    @GetMapping("/categoria/{slug}")
    public PaginaDTO<ProductoPublicoDTO> porCategoria(
            @PathVariable("slug") String slug,
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return service.catalogo(consulta, false, slug);
    }

    // 4. Consultar detalle con presentaciones

    @GetMapping("/{slug}")
    public ProductoDetalleDTO detalle(
            @PathVariable("slug") String slug) {

        return presentaciones.detallePublico(slug);
    }
}
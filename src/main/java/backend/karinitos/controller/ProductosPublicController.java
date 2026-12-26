package backend.karinitos.controller;

import backend.karinitos.dto.productos.*;
import backend.karinitos.dto.imagenes.ImagenDTO;

import backend.karinitos.service.ProductosService;
import backend.karinitos.service.PresentacionesService;
import backend.karinitos.service.ImagenProductoService;

import org.springframework.transaction.annotation.*;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/productos")
@RequiredArgsConstructor
@Transactional(
    readOnly = true,
    isolation = Isolation.REPEATABLE_READ
)
public class ProductosPublicController {

    private final ProductosService service;
    private final PresentacionesService presentaciones;
    private final ImagenProductoService imagenes;

    // 1. Catálogo público

    @GetMapping
    public PaginaDTO<ImagenDTO.Tarjeta> listar(
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return imagenes.portadas(
                service.catalogo(consulta, false, null)
        );
    }

    // 2. Productos destacados

    @GetMapping("/destacados")
    public PaginaDTO<ImagenDTO.Tarjeta> destacados(
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return imagenes.portadas(
                service.catalogo(consulta, true, null)
        );
    }

    // 3. Productos por categoría

    @GetMapping("/categoria/{slug}")
    public PaginaDTO<ImagenDTO.Tarjeta> porCategoria(
            @PathVariable("slug") String slug,
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return imagenes.portadas(
                service.catalogo(consulta, false, slug)
        );
    }

    // 4. Detalle del producto

    @GetMapping("/{slug}")
    public ImagenDTO.Detalle detalle(
            @PathVariable("slug") String slug) {

        return imagenes.detalle(
                presentaciones.detallePublico(slug)
        );
    }
}

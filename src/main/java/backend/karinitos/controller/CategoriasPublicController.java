package backend.karinitos.controller;

import backend.karinitos.dto.categorias.CategoriaResponseDTO;
import backend.karinitos.service.CategoriasService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/categorias")
@RequiredArgsConstructor
public class CategoriasPublicController {

    private final CategoriasService service;

    // ==========================================
    // LISTAR CATEGORÍAS ACTIVAS
    // ==========================================

    @GetMapping
    public List<CategoriaResponseDTO> listarActivas() {

        return service.listarActivas();
    }

    // ==========================================
    // BUSCAR CATEGORÍA ACTIVA POR SLUG
    // ==========================================

    @GetMapping("/{slug}")
    public CategoriaResponseDTO buscarPorSlug(
            @PathVariable("slug") String slug) {

        return service.buscarActivaPorSlug(slug);
    }
}
package backend.karinitos.service;

import backend.karinitos.dto.categorias.*;

import java.util.List;

public interface CategoriasService {

    // ==========================================
    // ADMINISTRACIÓN
    // ==========================================

    List<CategoriaResponseDTO> listar();

    CategoriaResponseDTO buscarPorId(Long id);

    CategoriaResponseDTO registrar(
            CategoriaRegistroDTO dto
    );

    CategoriaResponseDTO actualizar(
            Long id,
            CategoriaUpdateDTO dto
    );

    CategoriaResponseDTO cambiarEstado(
            Long id,
            CategoriaEstadoDTO dto
    );

    CategoriaResponseDTO cambiarOrden(
            Long id,
            CategoriaOrdenDTO dto
    );

    // ==========================================
    // CATÁLOGO PÚBLICO
    // ==========================================

    List<CategoriaResponseDTO> listarActivas();

    CategoriaResponseDTO buscarActivaPorSlug(
            String slug
    );
}
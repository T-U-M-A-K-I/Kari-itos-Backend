package backend.karinitos.service;

import backend.karinitos.dto.productos.*;

public interface ProductosService {

    ProductoResponseDTO registrar(ProductoRegistroDTO dto);

    PaginaDTO<ProductoResponseDTO> listar(ConsultaProductosDTO consulta);

    ProductoResponseDTO buscarPorId(Long id);

    ProductoResponseDTO actualizar(Long id, ProductoUpdateDTO dto);

    ProductoResponseDTO cambiarEstado(Long id, ProductoEstadoDTO dto);

    ProductoResponseDTO cambiarDestacado(Long id, ProductoDestacadoDTO dto);

    PaginaDTO<ProductoPublicoDTO> catalogo(
            ConsultaProductosDTO consulta,
            boolean destacados,
            String categoria
    );

    ProductoPublicoDTO buscarPorSlug(String slug);
}
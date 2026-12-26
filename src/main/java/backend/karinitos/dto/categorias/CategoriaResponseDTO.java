package backend.karinitos.dto.categorias;

public record CategoriaResponseDTO(

        Long idCategoria,

        String nombre,

        String slug,

        String descripcion,

        String imagenUrl,

        Integer orden,

        Boolean activo

) {
}
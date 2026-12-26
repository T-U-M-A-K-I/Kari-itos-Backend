package backend.karinitos.dto.categorias;

import jakarta.validation.constraints.NotNull;

public record CategoriaEstadoDTO(

        @NotNull(
            message = "Indica si la categoría está activa"
        )
        Boolean activo

) {
}
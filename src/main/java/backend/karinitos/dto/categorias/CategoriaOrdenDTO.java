package backend.karinitos.dto.categorias;

import jakarta.validation.constraints.*;

public record CategoriaOrdenDTO(

        @NotNull(message = "El orden es obligatorio")
        @PositiveOrZero(
            message = "El orden debe ser cero o mayor"
        )
        Integer orden

) {
}
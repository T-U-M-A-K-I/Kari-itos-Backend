package backend.karinitos.dto.categorias;

import jakarta.validation.constraints.*;

public record CategoriaRegistroDTO(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(
            max = 100,
            message = "El nombre admite hasta 100 caracteres"
        )
        String nombre,

        String descripcion,

        String imagenUrl,

        @PositiveOrZero(
            message = "El orden debe ser cero o mayor"
        )
        Integer orden

) {
}
package backend.karinitos.dto.productos;

import jakarta.validation.constraints.*;

public record ProductoRegistroDTO(

    @NotNull(message = "es obligatorio")
    @Positive(message = "debe ser positivo")
    Long idCategoria,

    @NotBlank(message = "es obligatorio")
    @Size(max = 150, message = "máximo 150 caracteres")
    String nombre,

    String descripcion,

    Boolean destacado,

    @Size(max = 160, message = "máximo 160 caracteres")
    String metaTitulo,

    @Size(max = 320, message = "máximo 320 caracteres")
    String metaDescripcion

) {}
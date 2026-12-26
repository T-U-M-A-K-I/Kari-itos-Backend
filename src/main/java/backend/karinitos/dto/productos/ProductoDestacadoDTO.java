package backend.karinitos.dto.productos;

import jakarta.validation.constraints.NotNull;

public record ProductoDestacadoDTO(

    @NotNull(message = "es obligatorio")
    Boolean destacado

) {}
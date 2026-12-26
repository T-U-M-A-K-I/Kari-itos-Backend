package backend.karinitos.dto.productos;

import jakarta.validation.constraints.NotNull;

public record ProductoEstadoDTO(

    @NotNull(message = "es obligatorio")
    Boolean activo

) {}
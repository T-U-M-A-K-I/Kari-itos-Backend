package backend.karinitos.dto.atributos;

import jakarta.validation.constraints.NotNull;

public record AtributoEstadoDTO(

    @NotNull(message = "es obligatorio")
    Boolean activo

) {}
package backend.karinitos.dto.presentaciones;

import jakarta.validation.constraints.NotNull;

public record PresentacionEstadoDTO(

    @NotNull(message = "es obligatorio")
    Boolean activo

) {}
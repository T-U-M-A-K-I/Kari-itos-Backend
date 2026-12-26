package backend.karinitos.dto.presentaciones;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record PresentacionLoteDTO(

    @NotEmpty(message = "envía al menos una presentación")
    List<
        @NotNull(message = "es obligatorio")
        @Valid PresentacionRegistroDTO
    > presentaciones

) {}

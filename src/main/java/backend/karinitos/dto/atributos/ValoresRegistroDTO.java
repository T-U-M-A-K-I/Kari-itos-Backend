package backend.karinitos.dto.atributos;

import jakarta.validation.constraints.*;

import java.util.List;

public record ValoresRegistroDTO(

    @NotEmpty(message = "envía al menos un valor")
    List<
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 120, message = "máximo 120 caracteres")
        String
    > valores

) {}

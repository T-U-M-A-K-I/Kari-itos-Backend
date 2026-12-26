package backend.karinitos.dto.atributos;

import jakarta.validation.constraints.*;

import java.util.List;

public record AtributoRegistroDTO(

    @NotBlank(message = "es obligatorio")
    @Size(max = 80, message = "máximo 80 caracteres")
    String nombre,

    List<
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 120, message = "máximo 120 caracteres")
        String
    > valores

) {}
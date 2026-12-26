package backend.karinitos.dto.atributos;

import jakarta.validation.constraints.*;

public record AtributoUpdateDTO(

    @NotBlank(message = "es obligatorio")
    @Size(max = 80, message = "máximo 80 caracteres")
    String nombre

) {}
package backend.karinitos.dto.atributos;

import jakarta.validation.constraints.*;

public record ValorUpdateDTO(

    @NotBlank(message = "es obligatorio")
    @Size(max = 120, message = "máximo 120 caracteres")
    String valor

) {}
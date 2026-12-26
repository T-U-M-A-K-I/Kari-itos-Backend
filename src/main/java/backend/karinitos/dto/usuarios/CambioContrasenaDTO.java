
package backend.karinitos.dto.usuarios;

import jakarta.validation.constraints.*;

public record CambioContrasenaDTO(

    @NotBlank(message = "La contraseña actual es obligatoria")
    String contrasenaActual,

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(
        min = 8,
        max = 72,
        message = "La nueva contraseña debe tener entre 8 y 72 caracteres"
    )
    String contrasenaNueva
) {}
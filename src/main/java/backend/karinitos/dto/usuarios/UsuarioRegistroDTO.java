
package backend.karinitos.dto.usuarios;

import jakarta.validation.constraints.*;

public record UsuarioRegistroDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    String nombre,

    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 4, max = 60)
    @Pattern(
        regexp = "^[a-zA-Z0-9._-]+$",
        message = "El usuario contiene caracteres no permitidos"
    )
    String usuario,

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(
        min = 8,
        max = 72,
        message = "La contraseña debe tener entre 8 y 72 caracteres"
    )
    String contrasena
) {}


package backend.karinitos.dto.usuarios;

import java.time.OffsetDateTime;

public record UsuarioResponseDTO(
    Long idUsuario,
    String nombre,
    String usuario,
    Boolean activo,
    OffsetDateTime fechaRegistro,
    OffsetDateTime ultimoAcceso
) {}
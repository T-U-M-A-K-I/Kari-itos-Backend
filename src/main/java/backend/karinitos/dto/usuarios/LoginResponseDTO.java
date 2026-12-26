
package backend.karinitos.dto.usuarios;

public record LoginResponseDTO(
    Boolean authenticated,
    String token,
    String tipoToken,
    Long expiresIn,
    UsuarioResponseDTO usuario,
    String message
) {}
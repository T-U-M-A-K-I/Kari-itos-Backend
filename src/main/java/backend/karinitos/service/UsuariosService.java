
package backend.karinitos.service;

import backend.karinitos.dto.usuarios.*;

import java.util.List;

public interface UsuariosService {

    List<UsuarioResponseDTO> listarUsuarios();

    UsuarioResponseDTO registrarUsuario(
        UsuarioRegistroDTO dto
    );

    void cambiarContrasena(
        Long idUsuario,
        CambioContrasenaDTO dto,
        String usuarioAutenticado
    );
}
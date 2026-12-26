
package backend.karinitos.service.impl;

import backend.karinitos.dto.usuarios.CambioContrasenaDTO;
import backend.karinitos.dto.usuarios.UsuarioRegistroDTO;
import backend.karinitos.dto.usuarios.UsuarioResponseDTO;
import backend.karinitos.exception.RecursoNoEncontradoException;
import backend.karinitos.exception.ReglaNegocioException;
import backend.karinitos.model.UsuariosModel;
import backend.karinitos.repository.UsuariosRepository;
import backend.karinitos.service.UsuariosService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuariosServiceImpl implements UsuariosService {

    private final UsuariosRepository usuariosRepository;
    private final PasswordEncoder passwordEncoder;

    // ==========================================
    // LISTAR USUARIOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarUsuarios() {

        return usuariosRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    // ==========================================
    // REGISTRAR USUARIO
    // ==========================================

    @Override
    @Transactional
    public UsuarioResponseDTO registrarUsuario(
            UsuarioRegistroDTO dto) {

        String username = dto.usuario().trim();

        if (usuariosRepository.existsByUsuario(username)) {
            throw new ReglaNegocioException(
                    "El nombre de usuario ya está registrado");
        }

        UsuariosModel usuario = UsuariosModel.builder()
                .nombre(dto.nombre().trim())
                .usuario(username)
                .contrasenaHash(
                        passwordEncoder.encode(dto.contrasena()))
                .activo(true)
                .build();

        return convertirDTO(
                usuariosRepository.save(usuario));
    }

    // ==========================================
    // CAMBIAR CONTRASEÑA
    // ==========================================

    @Override
    @Transactional
    public void cambiarContrasena(
            Long idUsuario,
            CambioContrasenaDTO dto,
            String usuarioAutenticado) {

        UsuariosModel usuario = usuariosRepository
                .findById(idUsuario)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"));

        // Verificar propietario de la cuenta
        if (!usuario.getUsuario().equals(usuarioAutenticado)) {
            throw new AccessDeniedException(
                    "No puede modificar la contraseña de otro usuario");
        }

        // Verificar contraseña actual
        if (!passwordEncoder.matches(
                dto.contrasenaActual(),
                usuario.getContrasenaHash())) {

            throw new BadCredentialsException(
                    "Contraseña actual incorrecta");
        }

        // Verificar que la nueva contraseña sea diferente
        if (passwordEncoder.matches(
                dto.contrasenaNueva(),
                usuario.getContrasenaHash())) {

            throw new ReglaNegocioException(
                    "La nueva contraseña debe ser diferente");
        }

        // Generar nuevo hash
        usuario.setContrasenaHash(
                passwordEncoder.encode(dto.contrasenaNueva()));

        usuariosRepository.save(usuario);
    }

    // ==========================================
    // CONVERTIR ENTIDAD A DTO
    // ==========================================

    private UsuarioResponseDTO convertirDTO(
            UsuariosModel usuario) {

        return new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getUsuario(),
                usuario.getActivo(),
                usuario.getFechaRegistro(),
                usuario.getUltimoAcceso());
    }
}

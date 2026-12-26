
package backend.karinitos.service.impl;

import backend.karinitos.dto.usuarios.*;
import backend.karinitos.model.UsuariosModel;
import backend.karinitos.repository.UsuariosRepository;
import backend.karinitos.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

import backend.karinitos.service.AuthService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuariosRepository usuariosRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public LoginResponseDTO iniciarSesion(LoginRequestDTO dto) {

        UsuariosModel usuario = usuariosRepository
            .findByUsuarioAndActivoTrue(dto.usuario())
            .orElseThrow(() ->
                new BadCredentialsException(
                    "Credenciales incorrectas"
                )
            );

        if (!passwordEncoder.matches(
                dto.contrasena(),
                usuario.getContrasenaHash())) {

            throw new BadCredentialsException(
                "Credenciales incorrectas"
            );
        }

        usuario.setUltimoAcceso(OffsetDateTime.now());
        usuariosRepository.save(usuario);

        String token = jwtService.generarToken(
            usuario.getUsuario()
        );

        UsuarioResponseDTO usuarioDTO = new UsuarioResponseDTO(
            usuario.getIdUsuario(),
            usuario.getNombre(),
            usuario.getUsuario(),
            usuario.getActivo(),
            usuario.getFechaRegistro(),
            usuario.getUltimoAcceso()
        );

        return new LoginResponseDTO(
            true,
            token,
            "Bearer",
            jwtService.getExpiracion(),
            usuarioDTO,
            "Inicio de sesión exitoso"
        );
    }
}
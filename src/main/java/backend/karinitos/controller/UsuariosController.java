package backend.karinitos.controller;

import backend.karinitos.dto.usuarios.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import backend.karinitos.service.UsuariosService;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuariosController {

    private final UsuariosService usuariosService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarUsuarios() {

        return ResponseEntity.ok(
            usuariosService.listarUsuarios()
        );
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> registrarUsuario(
            @Valid @RequestBody UsuarioRegistroDTO dto) {

        UsuarioResponseDTO usuario =
            usuariosService.registrarUsuario(dto);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(usuario);
    }

    @PatchMapping("/{id}/contrasena")
    public ResponseEntity<Void> cambiarContrasena(
            @PathVariable("id") Long idUsuario,
            @Valid @RequestBody CambioContrasenaDTO dto,
            Authentication authentication) {

        usuariosService.cambiarContrasena(
            idUsuario,
            dto,
            authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}
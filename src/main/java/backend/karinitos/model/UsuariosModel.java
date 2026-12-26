
package backend.karinitos.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuariosModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "usuario", nullable = false,
            unique = true, length = 60)
    private String usuario;

    @Column(name = "contrasena_hash", nullable = false,
            length = 255)
    private String contrasenaHash;

    @Builder.Default
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_registro", nullable = false,
            updatable = false)
    private OffsetDateTime fechaRegistro;

    @Column(name = "ultimo_acceso")
    private OffsetDateTime ultimoAcceso;

    @PrePersist
    public void prePersist() {

        if (fechaRegistro == null) {
            fechaRegistro = OffsetDateTime.now();
        }

        if (activo == null) {
            activo = true;
        }
    }
}

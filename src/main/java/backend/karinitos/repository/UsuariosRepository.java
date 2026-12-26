
package backend.karinitos.repository;

import backend.karinitos.model.UsuariosModel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuariosRepository
        extends JpaRepository<UsuariosModel, Long> {

    Optional<UsuariosModel> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);

    Optional<UsuariosModel> findByUsuarioAndActivoTrue(
        String usuario
    );
}
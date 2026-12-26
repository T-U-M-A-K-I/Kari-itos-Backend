package backend.karinitos.repository;

import backend.karinitos.model.AtributosModel;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AtributosRepository extends JpaRepository<AtributosModel, Long> {

    @EntityGraph(attributePaths = "valores")
    List<AtributosModel> findAllByOrderByIdAtributoAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdAtributoNot(
            String nombre,
            Long id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AtributosModel a where a.idAtributo = :id")
    Optional<AtributosModel> bloquear(@Param("id") Long id);
}
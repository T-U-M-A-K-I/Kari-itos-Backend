package backend.karinitos.repository;

import backend.karinitos.model.ValoresAtributoModel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ValoresAtributoRepository
        extends JpaRepository<ValoresAtributoModel, Long> {

    Optional<ValoresAtributoModel> findByIdValorAndAtributo_IdAtributo(
            Long idValor,
            Long idAtributo
    );
}
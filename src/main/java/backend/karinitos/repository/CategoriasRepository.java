package backend.karinitos.repository;

import backend.karinitos.model.CategoriasModel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriasRepository
        extends JpaRepository<CategoriasModel, Long> {

    // Listar todas las categorías ordenadas
    List<CategoriasModel>
        findAllByOrderByOrdenAscIdCategoriaAsc();

    // Listar únicamente categorías activas
    List<CategoriasModel>
        findByActivoTrueOrderByOrdenAscIdCategoriaAsc();

    // Buscar una categoría activa mediante su slug
    Optional<CategoriasModel>
        findBySlugAndActivoTrue(String slug);

    // Verificar nombre duplicado durante el registro
    boolean existsByNombreIgnoreCase(String nombre);

    // Verificar nombre duplicado durante la modificación
    boolean existsByNombreIgnoreCaseAndIdCategoriaNot(
            String nombre,
            Long id
    );

    // Verificar slug duplicado
    boolean existsBySlug(String slug);
}
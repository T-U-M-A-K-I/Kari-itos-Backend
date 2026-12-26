package backend.karinitos.repository;

import backend.karinitos.model.*;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface PresentacionesRepository
        extends JpaRepository<PresentacionesProductoModel, Long> {

    @Query(
        value = "select nextval('public.sku_presentacion_seq')",
        nativeQuery = true
    )
    long siguienteSku();

    boolean existsByCodigoIgnoreCase(String codigo);

    @EntityGraph(attributePaths = "valores.atributo")
    Optional<PresentacionesProductoModel> findByCodigoIgnoreCase(String codigo);

    @EntityGraph(attributePaths = "valores.atributo")
    Optional<PresentacionesProductoModel> findByCodigoBarras(String barras);

    @EntityGraph(attributePaths = "valores.atributo")
    List<PresentacionesProductoModel> findByProducto_IdProductoOrderByIdPresentacionAsc(
            Long idProducto
    );

    @EntityGraph(attributePaths = "valores.atributo")
    List<PresentacionesProductoModel> findByIdPresentacionInOrderByIdPresentacionDesc(
            List<Long> ids
    );

    @Query("""
        select v.idPresentacion
        from PresentacionesProductoModel v
        order by v.idPresentacion desc
        """)
    Page<Long> ids(Pageable pagina);

    @Query("""
        select v.producto.idProducto
        from PresentacionesProductoModel v
        where v.idPresentacion = :id
        """)
    Optional<Long> productoDe(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("""
        select v
        from ValoresAtributoModel v
        join fetch v.atributo
        where v.idValor in :ids
        order by v.idValor
        """)
    List<ValoresAtributoModel> opciones(
            @Param("ids") Collection<Long> ids
    );
}

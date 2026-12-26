package backend.karinitos.repository;

import backend.karinitos.model.ImagenProductoModel;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface ImagenProductoRepository
        extends JpaRepository<ImagenProductoModel, Long> {

    List<ImagenProductoModel> findByIdProductoOrderByOrden(Long idProducto);

    @Query("""
        select i.idProducto
        from ImagenProductoModel i
        where i.idImagen = :id
        """)
    Optional<Long> producto(@Param("id") Long id);

    String ASOCIADA = """
        select v.idPresentacion
        from PresentacionesProductoModel v
        join v.valores x
        where v.activo = true
        and v.precioOriginal > 0
        """;

    @Query(
        "select exists (" + ASOCIADA +
        " and v.producto.idProducto = :p and x.idValor = :valor)"
    )
    boolean admite(
        @Param("p") Long p,
        @Param("valor") Long valor
    );

    @Query(
        "select i from ImagenProductoModel i " +
        "where i.idProducto in :ids and " +
        "(i.idValor is null or exists (" + ASOCIADA +
        " and v.producto.idProducto = i.idProducto " +
        "and x.idValor = i.idValor)) " +
        "order by i.idProducto, i.orden"
    )
    List<ImagenProductoModel> visibles(
        @Param("ids") Collection<Long> ids
    );
}

package backend.karinitos.repository;

import backend.karinitos.dto.productos.ProductoPublicoDTO;
import backend.karinitos.model.ProductosModel;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ProductosRepository extends JpaRepository<ProductosModel, Long> {

    boolean existsBySlug(String slug);

    @EntityGraph(attributePaths = "categoria")
    Page<ProductosModel> findByNombreContainingIgnoreCaseOrderByIdProductoDesc(
            String nombre,
            Pageable pagina
    );

    String VISIBLES = """
        from ProductosModel p join p.categoria c
        join PresentacionesProductoModel v on v.producto = p
        where p.activo = true
          and c.activo = true
          and v.activo = true
          and v.precioOriginal > 0
          and (:soloDestacados = false or p.destacado = true)
          and (:categoria is null or c.slug = :categoria)
          and (:slug is null or p.slug = :slug)
          and locate(lower(:buscar), lower(p.nombre)) > 0
        """;

    @Query(
        value = """
            select new backend.karinitos.dto.productos.ProductoPublicoDTO(
                p.idProducto,
                p.nombre,
                p.slug,
                p.descripcion,
                c.nombre,
                c.slug,
                p.destacado,
                p.metaTitulo,
                p.metaDescripcion,
                min(v.precioOriginal)
            )
            """ + VISIBLES + """
            group by p.idProducto,
                     p.nombre,
                     p.slug,
                     p.descripcion,
                     c.nombre,
                     c.slug,
                     p.destacado,
                     p.metaTitulo,
                     p.metaDescripcion
            order by p.idProducto desc
            """,
        countQuery = "select count(distinct p.idProducto) " + VISIBLES
    )
    Page<ProductoPublicoDTO> catalogo(
            @Param("buscar") String buscar,
            @Param("soloDestacados") boolean soloDestacados,
            @Param("categoria") String categoria,
            @Param("slug") String slug,
            Pageable pagina
    );
}
package backend.karinitos.repository;

import backend.karinitos.dto.productos.ProductoPublicoDTO;
import backend.karinitos.model.ProductosModel;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ProductosRepository
        extends JpaRepository<ProductosModel, Long> {

    boolean existsBySlug(String slug);

    @EntityGraph(attributePaths = "categoria")
    Page<ProductosModel> findByNombreContainingIgnoreCaseOrderByIdProductoDesc(
            String nombre,
            Pageable pagina
    );

    String VISIBLES = """
        FROM ProductosModel p
        JOIN p.categoria c
        JOIN PrecioCatalogoModel v
            ON v.idProducto = p.idProducto
        WHERE (
            :soloOfertas = false
            OR (
                v.tipoDescuento IS NOT NULL
                AND v.disponible > 0
            )
        )
        AND (
            :soloDestacados = false
            OR p.destacado = true
        )
        AND (:categoria IS NULL OR c.slug = :categoria)
        AND (:slug IS NULL OR p.slug = :slug)
        AND locate(lower(:buscar), lower(p.nombre)) > 0
        """;

    @Query(
        value = """
        SELECT new backend.karinitos.dto.productos.ProductoPublicoDTO(
            p.idProducto,
            p.nombre,
            p.slug,
            p.descripcion,
            c.nombre,
            c.slug,
            p.destacado,
            p.metaTitulo,
            p.metaDescripcion,

            coalesce(
                min(case when v.disponible > 0
                    then v.precioFinal end),
                min(v.precioFinal)
            ),

            case when max(v.disponible) > 0
                then true else false end,

            coalesce(
                min(case when v.disponible > 0
                    then v.precioOriginal end),
                min(v.precioOriginal)
            ),

            v.tipoDescuento,
            v.valorDescuento,
            v.finOferta
        )
        """ + VISIBLES + """
        GROUP BY
            p.idProducto,
            p.nombre,
            p.slug,
            p.descripcion,
            c.nombre,
            c.slug,
            p.destacado,
            p.metaTitulo,
            p.metaDescripcion,
            v.tipoDescuento,
            v.valorDescuento,
            v.finOferta

        ORDER BY p.idProducto DESC
        """,
        countQuery = "SELECT COUNT(DISTINCT p.idProducto) " + VISIBLES
    )
    Page<ProductoPublicoDTO> filtrar(

            @Param("buscar") String buscar,
            @Param("soloDestacados") boolean destacados,
            @Param("categoria") String categoria,
            @Param("slug") String slug,
            @Param("soloOfertas") boolean ofertas,

            Pageable pagina
    );

    default Page<ProductoPublicoDTO> catalogo(
            String buscar,
            boolean destacados,
            String categoria,
            String slug,
            Pageable pagina) {

        return filtrar(
                buscar,
                destacados,
                categoria,
                slug,
                false,
                pagina
        );
    }
}
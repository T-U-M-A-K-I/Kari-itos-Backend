package backend.karinitos.repository;

import backend.karinitos.dto.descuentos.DescuentoDTO;
import backend.karinitos.dto.descuentos.DescuentoDTO.*;
import backend.karinitos.dto.productos.PaginaDTO;
import backend.karinitos.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class DescuentosRepository {

    private final JdbcTemplate db;

    private static final RowMapper<DescuentoDTO> FILA =
            DataClassRowMapper.newInstance(DescuentoDTO.class);

    // ==========================================
    // OBTENER DESCUENTO
    // ==========================================

    public DescuentoDTO obtener(Long id) {

        return db.query("""
                SELECT *
                FROM public.v_descuentos
                WHERE id_descuento = ?
                """, FILA, id)
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Descuento no encontrado"));
    }

    // ==========================================
    // LISTAR DESCUENTOS
    // ==========================================

    public PaginaDTO<DescuentoDTO> listar(
            Long producto,
            String estado,
            int pagina,
            int tamano) {

        String sql = """
                FROM public.v_descuentos
                WHERE (?::bigint IS NULL OR id_producto = ?)
                AND (?::text IS NULL OR estado = ?)
                """;

        long total = db.queryForObject(
                "SELECT COUNT(*) " + sql,
                Long.class,
                producto,
                producto,
                estado,
                estado
        );

        var datos = db.query(
                "SELECT * " + sql +
                " ORDER BY id_descuento DESC LIMIT ? OFFSET ?",
                FILA,
                producto,
                producto,
                estado,
                estado,
                tamano,
                (long) pagina * tamano
        );

        return new PaginaDTO<>(
                datos,
                pagina,
                tamano,
                total,
                Math.toIntExact((total + tamano - 1) / tamano)
        );
    }

    // ==========================================
    // BLOQUEAR PRODUCTO
    // ==========================================

    public boolean bloquear(Long id) {

        return db.queryForList("""
                SELECT p.activo AND c.activo
                FROM public.productos p
                JOIN public.categorias c USING(id_categoria)
                WHERE p.id_producto = ?
                FOR UPDATE OF p
                """, Boolean.class, id)
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Producto no encontrado"));
    }

    // ==========================================
    // FECHA ACTUAL DE POSTGRESQL
    // ==========================================

    public OffsetDateTime ahora() {

        return db.queryForObject(
                "SELECT now()",
                OffsetDateTime.class
        );
    }

    // ==========================================
    // PRECIO MINIMO
    // ==========================================

    public BigDecimal minimo(Long id) {

        return db.queryForObject("""
                SELECT MIN(precio_original)
                FROM public.presentaciones_producto
                WHERE id_producto = ?
                AND activo
                """, BigDecimal.class, id);
    }

    // ==========================================
    // CALCULAR PRECIO FINAL
    // ==========================================

    public BigDecimal calcular(
            BigDecimal precio,
            Registro d) {

        return db.queryForObject(
                "SELECT public.ks_precio_final(?,?,?)",
                BigDecimal.class,
                precio,
                d.tipo(),
                d.valor()
        );
    }

    // ==========================================
    // REGISTRAR DESCUENTO
    // ==========================================

    public Long insertar(
            Registro d,
            Long autor,
            OffsetDateTime inicio) {

        return db.queryForObject("""
                INSERT INTO public.descuentos(
                    id_producto,
                    id_usuario,
                    tipo,
                    valor,
                    fecha_inicio,
                    fecha_fin,
                    motivo
                )
                VALUES (
                    ?,
                    ?,
                    ?::public.tipo_descuento,
                    ?,
                    ?,
                    ?,
                    NULLIF(TRIM(?),'')
                )
                RETURNING id_descuento
                """,
                Long.class,
                d.idProducto(),
                autor,
                d.tipo(),
                d.valor(),
                inicio,
                d.fechaFin(),
                d.motivo()
        );
    }

    // ==========================================
    // DESACTIVAR DESCUENTO
    // ==========================================

    public int desactivar(Long id, Long autor) {

        return db.update("""
                UPDATE public.descuentos
                SET activo = false,
                    id_usuario_desactivacion = ?
                WHERE id_descuento = ?
                AND activo
                AND (
                    fecha_fin IS NULL
                    OR fecha_fin > clock_timestamp()
                )
                """, autor, id);
    }

    // ==========================================
    // CONSULTAR PRECIOS
    // ==========================================

    public List<Precio> precios(Long id) {

        return db.query("""
                SELECT
                    p.id_presentacion,
                    v.nombre,
                    p.precio_original,
                    p.precio_final,
                    p.precio_original - p.precio_final AS ahorro,
                    p.disponible > 0 AS disponible
                FROM public.v_precios_catalogo p
                JOIN public.presentaciones_producto v
                    USING(id_presentacion)
                WHERE p.id_producto = ?
                ORDER BY p.id_presentacion
                """,
                DataClassRowMapper.newInstance(Precio.class),
                id
        );
    }
}

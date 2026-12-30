package backend.karinitos.repository;

import backend.karinitos.dto.colecciones.ColeccionDTO.*;
import backend.karinitos.dto.productos.*;
import backend.karinitos.exception.RecursoNoEncontradoException;
import backend.karinitos.model.ColeccionModel;
import backend.karinitos.service.ImagenesService.ImagenSubida;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class ColeccionesRepository {

    private final JdbcTemplate db;

    private static final RowMapper<ColeccionModel> FILA =
            DataClassRowMapper.newInstance(ColeccionModel.class);

    private ColeccionModel una(String sql, Object valor) {

        return db.query(sql, FILA, valor)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Colección no encontrada"));
    }

    // Obtener colección por ID
    public ColeccionModel obtener(Long id, boolean bloquear) {

        return una(
                "select * from public.colecciones where id_coleccion=?"
                + (bloquear ? " for update" : ""),
                id
        );
    }

    // Obtener colección pública
    public ColeccionModel publica(String slug) {

        return una(
                "select * from public.colecciones where slug=? and activo",
                slug
        );
    }

    // Listar colecciones
    public PaginaDTO<ColeccionModel> listar(
            ConsultaProductosDTO q,
            Boolean activo,
            Boolean destacada) {

        String desde = """
                from public.colecciones
                where strpos(lower(nombre),lower(?))>0
                and (?::boolean is null or activo=?)
                and (?::boolean is null or destacada=?)
                """;

        long total = db.queryForObject(
                "select count(*) " + desde,
                Long.class,
                q.buscar(),
                activo,
                activo,
                destacada,
                destacada
        );

        var filas = db.query(
                "select * " + desde
                + " order by orden,id_coleccion limit ? offset ?",
                FILA,
                q.buscar(),
                activo,
                activo,
                destacada,
                destacada,
                q.tamano(),
                q.solicitud().getOffset()
        );

        return pagina(filas, q, total);
    }

    private <T> PaginaDTO<T> pagina(
            List<T> filas,
            ConsultaProductosDTO q,
            long total) {

        return new PaginaDTO<>(
                filas,
                q.pagina(),
                q.tamano(),
                total,
                Math.toIntExact((total + q.tamano() - 1) / q.tamano())
        );
    }

    // Registrar colección
    public Long crear(Datos d, String slug) {

        return db.queryForObject("""
                insert into public.colecciones(
                    nombre,
                    slug,
                    descripcion,
                    orden,
                    destacada
                )
                values(?,?,?,coalesce(?,0),coalesce(?,false))
                returning id_coleccion
                """,
                Long.class,
                d.nombre(),
                slug,
                d.descripcion(),
                d.orden(),
                d.destacada()
        );
    }

    // Modificar colección
    public void editar(Long id, Datos d) {

        db.update("""
                update public.colecciones
                set nombre=?,
                    descripcion=?,
                    orden=coalesce(?,orden),
                    destacada=coalesce(?,destacada)
                where id_coleccion=?
                """,
                d.nombre(),
                d.descripcion(),
                d.orden(),
                d.destacada(),
                id
        );
    }

    // Cambiar estado
    public void estado(Long id, boolean activo) {

        db.update(
                "update public.colecciones set activo=? where id_coleccion=?",
                activo,
                id
        );
    }

    // Productos asociados
    public List<Miembro> miembros(Long id) {

        return db.query("""
                select
                    p.id_producto,
                    p.nombre,
                    p.slug,
                    cp.orden,
                    p.activo
                from public.colecciones_productos cp
                join public.productos p using(id_producto)
                where cp.id_coleccion=?
                order by cp.orden
                """,
                DataClassRowMapper.newInstance(Miembro.class),
                id
        );
    }

    // Validar productos existentes
    public int existentes(List<Long> ids) {

        return db.queryForObject(
                "select count(*) from public.productos where id_producto=any(?::bigint[])",
                Integer.class,
                (Object) ids.toArray(Long[]::new)
        );
    }

    // Agregar productos
    public void agregar(Long id, List<Long> ids) {

        db.update("""
                insert into public.colecciones_productos(
                    id_coleccion,
                    id_producto,
                    orden
                )
                select
                    ?,
                    x.producto,
                    (base.ultimo+x.pos)::int
                from unnest(?::bigint[])
                    with ordinality x(producto,pos)
                cross join (
                    select coalesce(max(orden),0) as ultimo
                    from public.colecciones_productos
                    where id_coleccion=?
                ) base
                """,
                id,
                ids.toArray(Long[]::new),
                id
        );
    }

    // Reordenar productos
    public void ordenar(Long id, List<Long> ids) {

        db.update("""
                update public.colecciones_productos cp
                set orden=x.pos::int
                from unnest(?::bigint[])
                    with ordinality x(producto,pos)
                where cp.id_coleccion=?
                and cp.id_producto=x.producto
                """,
                ids.toArray(Long[]::new),
                id
        );
    }

    // Retirar producto
    public void retirar(Long id, Long producto) {

        var quitadas = db.queryForList("""
                delete from public.colecciones_productos
                where id_coleccion=?
                and id_producto=?
                returning orden
                """,
                Integer.class,
                id,
                producto
        );

        if (quitadas.isEmpty()) {
            throw new RecursoNoEncontradoException(
                    "El producto no pertenece a la colección");
        }

        db.update("""
                update public.colecciones_productos
                set orden=orden-1
                where id_coleccion=?
                and orden>?
                """,
                id,
                quitadas.getFirst()
        );
    }

    // Catálogo público
    public PaginaDTO<ProductoPublicoDTO> catalogo(
            Long id,
            ConsultaProductosDTO q) {

        String desde = """
                from public.v_productos_coleccion
                where id_coleccion=?
                and strpos(lower(nombre),lower(?))>0
                """;

        long total = db.queryForObject(
                "select count(*) " + desde,
                Long.class,
                id,
                q.buscar()
        );

        var filas = db.query(
                "select * " + desde + " order by orden limit ? offset ?",
                DataClassRowMapper.newInstance(ProductoPublicoDTO.class),
                id,
                q.buscar(),
                q.tamano(),
                q.solicitud().getOffset()
        );

        return pagina(filas, q, total);
    }

    // Actualizar portada
    public void imagen(ColeccionModel c, ImagenSubida nueva) {

        db.update("""
                update public.colecciones
                set imagen_url=?,
                    imagen_public_id=?
                where id_coleccion=?
                """,
                nueva == null ? null : nueva.url(),
                nueva == null ? null : nueva.publicId(),
                c.idColeccion()
        );

        String vieja = c.imagenPublicId();

        if (vieja != null && vieja.startsWith(
                "karinitos/colecciones/" + c.idColeccion() + "/")) {

            db.update("""
                    insert into public.borrados_imagen_producto(public_id)
                    values (?)
                    on conflict do nothing
                    """,
                    vieja
            );
        }
    }
}
package backend.karinitos.repository;

import backend.karinitos.dto.inventario.InventarioDTO;
import backend.karinitos.dto.inventario.InventarioDTO.*;
import backend.karinitos.dto.productos.PaginaDTO;
import backend.karinitos.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.*;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Repository
@RequiredArgsConstructor
public class InventarioRepository {

    private final JdbcTemplate db;

    private <T> List<T> filas(Class<T> clase, String sql, Object... args) {
        return db.query(sql, DataClassRowMapper.newInstance(clase), args);
    }

    private <T> PaginaDTO<T> pagina(
            Class<T> clase,
            String desde,
            String orden,
            int pag,
            int tam,
            Object... args) {

        if (pag < 0 || tam < 1 || tam > 100) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "Página desde 0, tamaño de 1 a 100");
        }

        long total = db.queryForObject("select count(*) " + desde, Long.class, args);

        var datos = filas(
                clase,
                "select * " + desde
                        + " order by " + orden
                        + " desc limit " + tam
                        + " offset " + (long) pag * tam,
                args);

        return new PaginaDTO<>(datos, pag, tam, total, Math.toIntExact((total + tam - 1) / tam));
    }

    // LISTAR INVENTARIO

    public PaginaDTO<InventarioDTO> listar(String estado, int pag, int tam) {

        return pagina(
                InventarioDTO.class,
                "from v_inventario where (?::text is null or estado=?)",
                "id_presentacion",
                pag, tam, estado, estado);
    }

    // INVENTARIO POR PRODUCTO

    public List<InventarioDTO> producto(Long id) {

        if (!db.queryForObject(
                "select exists(select 1 from productos where id_producto=?)",
                Boolean.class, id)) {

            throw new RecursoNoEncontradoException("Producto no encontrado");
        }

        return filas(
                InventarioDTO.class,
                "select * from v_inventario where id_producto=? order by id_presentacion",
                id);
    }

    // SALDO POR PRESENTACIÓN

    public InventarioDTO saldo(Long id) {

        return filas(
                InventarioDTO.class,
                "select * from v_inventario where id_presentacion=?",
                id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("Presentación no encontrada"));
    }

    // BLOQUEO PARA OPERACIONES SIMULTÁNEAS

    public InventarioDTO bloquear(Long id) {

        db.queryForList("""
                select id_presentacion
                from presentaciones_producto
                where id_presentacion=?
                for update
                """, id);

        return saldo(id);
    }

    // REGISTRAR MOVIMIENTO

    public Movimiento anotar(
            Long id,
            Long autor,
            String tipo,
            int cantidad,
            String nota,
            Long reserva,
            boolean automatico,
            UUID operacion) {

        return filas(Movimiento.class, """
                insert into movimientos_stock(
                    id_presentacion,
                    id_usuario,
                    tipo,
                    cantidad,
                    observacion,
                    id_reserva,
                    automatico,
                    id_operacion
                )
                values (?,?,?::tipo_movimiento_stock,?,?,?,?,?)
                returning *
                """, id, autor, tipo, cantidad, nota, reserva, automatico, operacion).getFirst();
    }

    // HISTORIAL DE MOVIMIENTOS

    public PaginaDTO<Movimiento> historial(
            Long id,
            Long usuario,
            int pag,
            int tam) {

        return pagina(Movimiento.class, """
                from movimientos_stock
                where (?::bigint is null or id_presentacion=?)
                and (?::bigint is null or id_usuario=?)
                """, "id_movimiento", pag, tam, id, id, usuario, usuario);
    }

    // CREAR RESERVA

    public Reserva crear(Solicitud d, Long autor) {

        return filas(Reserva.class, """
                insert into reservas_stock(
                    id_presentacion,
                    id_usuario,
                    nombre_cliente,
                    telefono_cliente,
                    cantidad,
                    fecha_vencimiento,
                    observacion
                )
                values (?,?,?,?,?,?,?)
                returning *
                """,
                d.idPresentacion(),
                autor,
                d.nombreCliente(),
                d.telefonoCliente(),
                d.cantidad().intValueExact(),
                d.fechaVencimiento(),
                d.observacion()).getFirst();
    }

    // BUSCAR RESERVA

    public Reserva reserva(Long id, boolean bloquear) {

        return filas(
                Reserva.class,
                "select * from reservas_stock where id_reserva=?"
                        + (bloquear ? " for update" : ""),
                id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada"));
    }

    // LISTAR RESERVAS

    public PaginaDTO<Reserva> reservas(boolean activas, int pag, int tam) {

        return pagina(
                Reserva.class,
                "from reservas_stock" + (activas ? " where estado='ACTIVA'" : ""),
                "id_reserva",
                pag,
                tam);
    }

    // FINALIZAR RESERVA

    public Reserva cerrar(Long id, String estado) {

        return filas(Reserva.class, """
                update reservas_stock
                set estado=?::estado_reserva,
                    fecha_finalizacion=clock_timestamp()
                where id_reserva=?
                and estado='ACTIVA'
                returning *
                """, estado, id).getFirst();
    }

    // FECHA ACTUAL DE POSTGRESQL

    public OffsetDateTime ahora() {

        return db.queryForObject("select clock_timestamp()", OffsetDateTime.class);
    }

    // RESERVAS VENCIDAS

    public List<Long> vencidas() {

        return db.queryForList("""
                select id_reserva
                from reservas_stock
                where estado='ACTIVA'
                and fecha_vencimiento<=now()
                order by fecha_vencimiento, id_reserva
                limit 100
                """, Long.class);
    }
}
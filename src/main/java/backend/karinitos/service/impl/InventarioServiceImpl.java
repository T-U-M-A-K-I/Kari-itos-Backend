package backend.karinitos.service.impl;

import backend.karinitos.dto.inventario.InventarioDTO;
import backend.karinitos.dto.inventario.InventarioDTO.*;
import backend.karinitos.dto.productos.PaginaDTO;
import backend.karinitos.exception.ReglaNegocioException;
import backend.karinitos.repository.*;
import backend.karinitos.service.InventarioService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class InventarioServiceImpl implements InventarioService {

    private final InventarioRepository repo;
    private final UsuariosRepository usuarios;

    // LISTAR INVENTARIO

    @Override
    public PaginaDTO<InventarioDTO> listar(String estado, int pagina, int tamano) {

        return repo.listar(estado, pagina, tamano);
    }

    // SALDO POR PRESENTACIÓN

    @Override
    public InventarioDTO saldo(Long id) {

        return repo.saldo(id);
    }

    // INVENTARIO POR PRODUCTO

    @Override
    public List<InventarioDTO> producto(Long id) {

        return repo.producto(id);
    }

    // HISTORIAL DE MOVIMIENTOS

    @Override
    public PaginaDTO<Movimiento> historial(Long id, Long usuario, int pagina, int tamano) {

        return repo.historial(id, usuario, pagina, tamano);
    }

    // BUSCAR RESERVA

    @Override
    public Reserva reserva(Long id) {

        return repo.reserva(id, false);
    }

    // LISTAR RESERVAS

    @Override
    public PaginaDTO<Reserva> reservas(boolean activas, int pagina, int tamano) {

        return repo.reservas(activas, pagina, tamano);
    }

    // IDENTIFICAR AL USUARIO AUTENTICADO

    private Long autor(String login) {

        return usuarios.findByUsuarioAndActivoTrue(login)
                .orElseThrow(() -> new AccessDeniedException("Usuario inactivo"))
                .getIdUsuario();
    }

    // VALIDAR EXISTENCIAS

    private void validar(InventarioDTO s, int cantidad, boolean descontar) {

        if (!s.activo()) {
            throw new ReglaNegocioException(
                    "Presentación, producto o categoría inactivos");
        }

        if (descontar && cantidad > s.disponible()) {
            throw new ReglaNegocioException(
                    "Stock insuficiente. Disponible " + s.disponible());
        }
    }

    // REGISTRAR ENTRADA, SALIDA O AJUSTE

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Resultado registrar(String ruta, Operacion d, String login) {

        String tipo = switch (ruta) {

            case "entrada" -> "ENTRADA";

            case "salida" -> "SALIDA_DIRECTA";

            case "ajuste" -> {

                if (!"AJUSTE_ENTRADA".equals(d.tipo())
                        && !"AJUSTE_SALIDA".equals(d.tipo())) {

                    throw new ResponseStatusException(
                            BAD_REQUEST,
                            "Usa AJUSTE_ENTRADA o AJUSTE_SALIDA");
                }

                if (d.observacion() == null || d.observacion().isBlank()) {

                    throw new ResponseStatusException(
                            BAD_REQUEST,
                            "El ajuste requiere un motivo");
                }

                yield d.tipo();
            }

            default -> throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Operación desconocida");
        };

        if (d.tipo() != null && !tipo.equals(d.tipo())) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "El tipo no corresponde a la ruta");
        }

        Long usuario = autor(login);

        int n = d.cantidad().intValueExact();

        var s = repo.bloquear(d.idPresentacion());

        validar(s, n, tipo.equals("SALIDA_DIRECTA") || tipo.equals("AJUSTE_SALIDA"));

        var mov = repo.anotar(
                d.idPresentacion(),
                usuario,
                tipo,
                n,
                d.observacion(),
                null,
                false,
                d.idOperacion());

        return new Resultado(mov, repo.saldo(d.idPresentacion()));
    }

    // REGISTRAR RESERVA

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva reservar(Solicitud d, String login) {

        Long usuario = autor(login);

        var s = repo.bloquear(d.idPresentacion());

        validar(s, d.cantidad().intValueExact(), true);

        if (d.fechaVencimiento() != null
                && !d.fechaVencimiento().isAfter(repo.ahora())) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "El vencimiento debe ser futuro");
        }

        var r = repo.crear(d, usuario);

        repo.anotar(
                r.idPresentacion(),
                usuario,
                "RESERVA",
                r.cantidad(),
                d.observacion(),
                r.idReserva(),
                false,
                d.idOperacion());

        return r;
    }

    // CANCELAR O ENTREGAR RESERVA

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva cerrar(Long id, boolean entregar, String login) {

        return finalizar(id, entregar, autor(login));
    }

    // VENCIMIENTO AUTOMÁTICO

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void expirar(Long id) {

        finalizar(id, false, null);
    }

    // PROCESAMIENTO DEL CIERRE

    private Reserva finalizar(Long id, boolean entregar, Long actor) {

        boolean auto = actor == null;

        var r = repo.reserva(id, true);

        if (!"ACTIVA".equals(r.estado())) {

            if (auto) {
                return r;
            }

            throw new ReglaNegocioException("La reserva ya está cerrada");
        }

        repo.bloquear(r.idPresentacion());

        boolean vencida = r.fechaVencimiento() != null
                && !r.fechaVencimiento().isAfter(repo.ahora());

        if (auto && !vencida) {
            return r;
        }

        if (entregar && vencida) {
            throw new ReglaNegocioException("La reserva ha vencido");
        }

        String estado = entregar
                ? "ENTREGADA"
                : vencida ? "EXPIRADA" : "CANCELADA";

        var cerrada = repo.cerrar(id, estado);

        repo.anotar(
                r.idPresentacion(),
                auto ? r.idUsuario() : actor,
                entregar ? "SALIDA_RESERVADA" : "LIBERACION",
                r.cantidad(),
                estado,
                id,
                auto,
                null);

        return cerrada;
    }
}
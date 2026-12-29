package backend.karinitos.service.impl;

import backend.karinitos.dto.descuentos.DescuentoDTO;
import backend.karinitos.dto.descuentos.DescuentoDTO.*;
import backend.karinitos.dto.imagenes.ImagenDTO;
import backend.karinitos.dto.productos.*;
import backend.karinitos.exception.*;
import backend.karinitos.repository.*;
import backend.karinitos.service.*;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@RequiredArgsConstructor
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public class DescuentosServiceImpl implements DescuentosService {

    private final DescuentosRepository repo;
    private final UsuariosRepository usuarios;
    private final ProductosRepository productos;
    private final ImagenProductoService imagenes;

    // ==========================================
    // USUARIO AUTENTICADO
    // ==========================================

    private Long autor(String login) {

        return usuarios.findByUsuarioAndActivoTrue(login)
                .orElseThrow(() ->
                        new AccessDeniedException("Usuario inactivo"))
                .getIdUsuario();
    }

    // ==========================================
    // REGISTRAR DESCUENTO
    // ==========================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public DescuentoDTO registrar(Registro d, String login) {

        if ("PORCENTAJE".equals(d.tipo())
                && d.valor().compareTo(BigDecimal.valueOf(100)) >= 0) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "El porcentaje debe ser menor que 100"
            );
        }

        Long usuario = autor(login);

        if (!repo.bloquear(d.idProducto())) {

            throw new ReglaNegocioException(
                    "Producto o categoría inactivos"
            );
        }

        OffsetDateTime ahora = repo.ahora();

        OffsetDateTime inicio =
                d.fechaInicio() == null ? ahora : d.fechaInicio();

        if (d.fechaFin() != null
                && (!d.fechaFin().isAfter(inicio)
                || !d.fechaFin().isAfter(ahora))) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "El fin debe ser futuro y posterior al inicio"
            );
        }

        var minimo = repo.minimo(d.idProducto());

        if (minimo == null) {

            throw new ReglaNegocioException(
                    "El producto necesita una presentación activa"
            );
        }

        var precio = repo.calcular(minimo, d);

        if (precio.signum() <= 0
                || precio.compareTo(minimo) >= 0) {

            throw new ReglaNegocioException(
                    "El precio final debe ser positivo y menor que "
                            + minimo
            );
        }

        try {

            return repo.obtener(repo.insertar(d, usuario, inicio));

        } catch (DataIntegrityViolationException e) {

            if (e.getMostSpecificCause()
                    instanceof java.sql.SQLException sql
                    && "23P01".equals(sql.getSQLState())) {

                throw new ReglaNegocioException(
                        "El producto ya tiene un descuento en ese período"
                );
            }

            throw e;
        }
    }

    // ==========================================
    // OBTENER DESCUENTO
    // ==========================================

    @Override
    public DescuentoDTO obtener(Long id) {

        return repo.obtener(id);
    }

    // ==========================================
    // LISTAR DESCUENTOS
    // ==========================================

    @Override
    public PaginaDTO<DescuentoDTO> listar(
            Long producto,
            String estado,
            int pagina,
            int tamano) {

        if (pagina < 0
                || tamano < 1
                || tamano > 100
                || (producto != null && producto < 1)) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Revisa el producto, la página y el tamaño de 1 a 100"
            );
        }

        if (estado != null
                && !Set.of(
                        "VIGENTE",
                        "PROGRAMADO",
                        "VENCIDO",
                        "DESACTIVADO"
                ).contains(estado)) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Estado de descuento inválido"
            );
        }

        return repo.listar(producto, estado, pagina, tamano);
    }

    // ==========================================
    // DESACTIVAR DESCUENTO
    // ==========================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public DescuentoDTO desactivar(Long id, String login) {

        Long usuario = autor(login);

        repo.obtener(id);

        if (repo.desactivar(id, usuario) == 0) {

            throw new ReglaNegocioException(
                    "La promoción ya terminó"
            );
        }

        return repo.obtener(id);
    }

    // ==========================================
    // PRECIOS POR PRESENTACION
    // ==========================================

    @Override
    public List<Precio> precios(Long id) {

        if (!productos.existsById(id)) {

            throw new RecursoNoEncontradoException(
                    "Producto no encontrado"
            );
        }

        return repo.precios(id);
    }

    // ==========================================
    // OFERTAS PUBLICAS
    // ==========================================

    @Override
    public PaginaDTO<ImagenDTO.Tarjeta> ofertas(
            ConsultaProductosDTO q) {

        return imagenes.portadas(
                PaginaDTO.de(
                        productos.filtrar(
                                q.buscar(),
                                false,
                                null,
                                null,
                                true,
                                q.solicitud()
                        )
                )
        );
    }
}
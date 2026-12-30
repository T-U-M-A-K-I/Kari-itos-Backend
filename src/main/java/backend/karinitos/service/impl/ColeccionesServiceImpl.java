package backend.karinitos.service.impl;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import backend.karinitos.dto.colecciones.ColeccionDTO;
import backend.karinitos.dto.colecciones.ColeccionDTO.Datos;
import backend.karinitos.dto.colecciones.ColeccionDTO.Detalle;
import backend.karinitos.dto.colecciones.ColeccionDTO.Productos;
import backend.karinitos.dto.colecciones.ColeccionDTO.Publica;
import backend.karinitos.dto.productos.ConsultaProductosDTO;
import backend.karinitos.dto.productos.PaginaDTO;
import backend.karinitos.exception.RecursoNoEncontradoException;
import backend.karinitos.exception.ReglaNegocioException;
import backend.karinitos.repository.ColeccionesRepository;
import backend.karinitos.service.ColeccionesService;
import backend.karinitos.service.ImagenProductoService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ColeccionesServiceImpl implements ColeccionesService {

    private final ColeccionesRepository repo;
    private final ImagenProductoService galeria;
    private final CloudinaryImagenesService nube;
    private final LimpiezaImagenes limpieza;
    private final TransactionTemplate tx;

    // Normalizar información
    private Datos limpiar(Datos d) {

        String nombre = Normalizer.normalize(
                d.nombre(),
                Normalizer.Form.NFC
        ).replaceAll("(?U)\\s+", " ").strip();

        String texto = d.descripcion();

        return new Datos(
                nombre,
                texto == null || texto.isBlank() ? null : texto.strip(),
                d.orden(),
                d.destacada()
        );
    }

    // Generar slug
    private String slug(String nombre) {

        String s = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (s.isEmpty()) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Usa alguna letra latina o número en el nombre");
        }

        return s;
    }

    // Registrar colección
    @Override
    @Transactional
    public ColeccionDTO crear(Datos datos) {

        var d = limpiar(datos);

        return repo.obtener(
                repo.crear(d, slug(d.nombre())),
                false
        ).dto();
    }

    // Modificar colección
    @Override
    @Transactional
    public ColeccionDTO editar(Long id, Datos datos) {

        var d = limpiar(datos);

        slug(d.nombre());

        repo.obtener(id, true);

        repo.editar(id, d);

        return repo.obtener(id, false).dto();
    }

    // Activar o desactivar
    @Override
    @Transactional
    public ColeccionDTO estado(Long id, boolean activo) {

        repo.obtener(id, true);

        repo.estado(id, activo);

        return repo.obtener(id, false).dto();
    }

    // Listar colecciones
    @Override
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public PaginaDTO<ColeccionDTO> listar(
            ConsultaProductosDTO q,
            Boolean activo,
            Boolean destacada) {

        var p = repo.listar(q, activo, destacada);

        return new PaginaDTO<>(
                p.contenido().stream().map(c -> c.dto()).toList(),
                p.pagina(),
                p.tamano(),
                p.totalElementos(),
                p.totalPaginas()
        );
    }

    // Detalle administrativo
    @Override
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public Detalle detalle(Long id) {

        return new Detalle(
                repo.obtener(id, false).dto(),
                repo.miembros(id)
        );
    }

    // Validar productos
    private Set<Long> validar(Long id, List<Long> ids) {

        if (new HashSet<>(ids).size() != ids.size()) {

            throw new ReglaNegocioException(
                    "Hay IDs repetidos en la lista");
        }

        repo.obtener(id, true);

        Set<Long> actuales = new HashSet<>();

        repo.miembros(id).forEach(
                p -> actuales.add(p.idProducto())
        );

        return actuales;
    }

    // Agregar productos
    @Override
    @Transactional
    public Detalle agregar(Long id, Productos productos) {

        var ids = productos.ids();

        var actuales = validar(id, ids);

        if (!Collections.disjoint(actuales, ids)) {

            throw new ReglaNegocioException(
                    "Algún producto ya está en la colección");
        }

        if (repo.existentes(ids) != ids.size()) {

            throw new RecursoNoEncontradoException(
                    "Algún producto no existe");
        }

        repo.agregar(id, ids);

        return detalle(id);
    }

    // Reordenar productos
    @Override
    @Transactional
    public Detalle ordenar(Long id, Productos productos) {

        var ids = productos.ids();

        if (!validar(id, ids).equals(new HashSet<>(ids))) {

            throw new ReglaNegocioException(
                    "Envía todos los productos de la colección exactamente una vez");
        }

        repo.ordenar(id, ids);

        return detalle(id);
    }

    // Retirar producto
    @Override
    @Transactional
    public Detalle retirar(Long id, Long producto) {

        repo.obtener(id, true);

        repo.retirar(id, producto);

        return detalle(id);
    }

    // Subir o reemplazar portada
    @Override
    public ColeccionDTO subir(Long id, MultipartFile archivo) {

        repo.obtener(id, false);

        List<String> reservas = new ArrayList<>();

        try {

            var nueva = nube.subir(
                    archivo,
                    "karinitos/colecciones/" + id,
                    clave -> {
                        limpieza.reservar(clave);
                        reservas.add(clave);
                    }
            );

            return tx.execute(s -> {

                var c = repo.obtener(id, true);

                limpieza.confirmar(nueva.publicId());

                repo.imagen(c, nueva);

                return repo.obtener(id, false).dto();
            });

        } catch (RuntimeException e) {

            limpieza.adelantar(reservas);

            throw e;
        }
    }

    // Eliminar portada
    @Override
    @Transactional
    public ColeccionDTO quitarImagen(Long id) {

        repo.imagen(repo.obtener(id, true), null);

        return repo.obtener(id, false).dto();
    }

    // Consultar colección desde la tienda
    @Override
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public Publica publica(String slug, ConsultaProductosDTO q) {

        var c = repo.publica(slug);

        return new Publica(
                c.dto(),
                galeria.portadas(repo.catalogo(c.idColeccion(), q))
        );
    }
}
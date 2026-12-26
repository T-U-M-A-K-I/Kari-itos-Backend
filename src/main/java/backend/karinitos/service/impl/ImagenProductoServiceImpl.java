package backend.karinitos.service.impl;

import backend.karinitos.dto.imagenes.ImagenDTO;
import backend.karinitos.dto.presentaciones.ProductoDetalleDTO;
import backend.karinitos.dto.productos.*;
import backend.karinitos.exception.*;
import backend.karinitos.model.*;
import backend.karinitos.repository.ImagenProductoRepository;
import backend.karinitos.service.ImagenProductoService;
import backend.karinitos.service.ImagenesService.ImagenSubida;

import jakarta.persistence.*;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.function.*;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@RequiredArgsConstructor
public class ImagenProductoServiceImpl implements ImagenProductoService {

    private final ImagenProductoRepository repo;
    private final CloudinaryImagenesService nube;
    private final LimpiezaImagenes limpieza;
    private final EntityManager em;
    private final TransactionTemplate tx;

    @Value("${app.imagenes.max-por-producto:10}")
    private int maximo;

    // ==========================================
    // OBTENER GALERIA
    // ==========================================

    private List<ImagenProductoModel> galeria(
            Long p,
            boolean bloquear) {

        var modo = bloquear
                ? LockModeType.PESSIMISTIC_WRITE
                : LockModeType.NONE;

        if (em.find(ProductosModel.class, p, modo) == null) {
            throw new RecursoNoEncontradoException(
                    "Producto no encontrado"
            );
        }

        return new ArrayList<>(
                repo.findByIdProductoOrderByOrden(p)
        );
    }

    // ==========================================
    // OBTENER PRODUCTO DE UNA IMAGEN
    // ==========================================

    private Long producto(Long id) {

        return repo.producto(id).orElseThrow(this::ausente);
    }

    private RecursoNoEncontradoException ausente() {

        return new RecursoNoEncontradoException(
                "Imagen no encontrada"
        );
    }

    private ImagenProductoModel buscar(
            List<ImagenProductoModel> lista,
            Long id) {

        return lista.stream()
                .filter(i -> i.getIdImagen().equals(id))
                .findFirst()
                .orElseThrow(this::ausente);
    }

    // ==========================================
    // VALIDACIONES
    // ==========================================

    private void comprobar(
            Long p,
            ImagenDTO.Info info,
            int total) {

        if (total > maximo) {

            throw new ReglaNegocioException(
                    "Máximo " + maximo + " imágenes por producto"
            );
        }

        if (info.textoAlternativo() != null
                && info.textoAlternativo().length() > 180) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Máximo 180 caracteres de texto alternativo"
            );
        }

        if (info.idValor() != null
                && !repo.admite(p, info.idValor())) {

            throw new ReglaNegocioException(
                    "El valor debe pertenecer a una presentación activa del producto"
            );
        }
    }

    // ==========================================
    // ASIGNAR INFORMACION
    // ==========================================

    private void asignar(
            ImagenProductoModel i,
            ImagenDTO.Info info) {

        String texto = info.textoAlternativo();

        i.setTextoAlternativo(
                texto == null || texto.isBlank()
                        ? null
                        : texto.strip()
        );

        i.setIdValor(info.idValor());
    }

    private void vincular(
            ImagenProductoModel i,
            ImagenSubida foto) {

        limpieza.confirmar(foto.publicId());

        i.setImagenPublicId(foto.publicId());
        i.setUrlImagen(foto.url());
    }

    // ==========================================
    // CARGAR ARCHIVOS EN CLOUDINARY
    // ==========================================

    private <T> T cargar(
            Long p,
            List<MultipartFile> archivos,
            BiFunction<
                    List<ImagenProductoModel>,
                    List<ImagenSubida>,
                    T
            > guardar) {

        List<String> reservas = new ArrayList<>();

        try {

            var fotos = archivos.stream()
                    .map(a -> nube.subir(
                            a,
                            "karinitos/productos/" + p,
                            id -> {
                                limpieza.reservar(id);
                                reservas.add(id);
                            }
                    ))
                    .toList();

            return tx.execute(
                    s -> guardar.apply(galeria(p, true), fotos)
            );

        } catch (RuntimeException ex) {

            limpieza.adelantar(reservas);

            throw ex;
        }
    }

    // ==========================================
    // SUBIR IMAGENES
    // ==========================================

    @Override
    public List<ImagenDTO> subir(
            Long p,
            List<MultipartFile> archivos,
            ImagenDTO.Info info) {

        if (archivos.isEmpty()) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Faltan archivos"
            );
        }

        tx.executeWithoutResult(s ->
                comprobar(
                        p,
                        info,
                        galeria(p, false).size() + archivos.size()
                )
        );

        return cargar(p, archivos, (lista, fotos) -> {

            comprobar(p, info, lista.size() + fotos.size());

            int orden = lista.isEmpty()
                    ? 0
                    : lista.getLast().getOrden();

            List<ImagenProductoModel> nuevas = new ArrayList<>();

            for (var foto : fotos) {

                var i = new ImagenProductoModel();

                i.setIdProducto(p);
                i.setOrden(++orden);

                asignar(i, info);
                vincular(i, foto);

                nuevas.add(i);
            }

            repo.saveAllAndFlush(nuevas);

            int inicio = lista.size();

            lista.addAll(nuevas);

            var respuesta = orden == lista.size()
                    ? convertir(lista)
                    : numerar(lista);

            return respuesta.subList(inicio, lista.size());
        });
    }

    // ==========================================
    // LISTAR IMAGENES
    // ==========================================

    @Override
    public List<ImagenDTO> listar(Long p) {

        return tx.execute(
                s -> convertir(galeria(p, false))
        );
    }

    // ==========================================
    // REEMPLAZAR IMAGEN
    // ==========================================

    @Override
    public ImagenDTO reemplazar(
            Long id,
            MultipartFile archivo) {

        Long p = producto(id);

        return cargar(p, List.of(archivo), (lista, fotos) -> {

            var i = buscar(lista, id);

            limpieza.retirar(p, i.getImagenPublicId());

            vincular(i, fotos.getFirst());

            return dto(i, lista.indexOf(i) + 1);
        });
    }

    // ==========================================
    // MODIFICAR INFORMACION
    // ==========================================

    @Override
    public ImagenDTO informacion(
            Long id,
            ImagenDTO.Info info) {

        Long p = producto(id);

        return tx.execute(s -> {

            var lista = galeria(p, true);

            var i = buscar(lista, id);

            comprobar(p, info, 0);

            asignar(i, info);

            return dto(i, lista.indexOf(i) + 1);
        });
    }

    // ==========================================
    // ESTABLECER IMAGEN PRINCIPAL
    // ==========================================

    @Override
    public List<ImagenDTO> principal(Long id) {

        Long p = producto(id);

        return tx.execute(s -> {

            var lista = galeria(p, true);

            var i = buscar(lista, id);

            lista.remove(i);
            lista.addFirst(i);

            return numerar(lista);
        });
    }

    // ==========================================
    // REORDENAR GALERIA
    // ==========================================

    @Override
    public List<ImagenDTO> ordenar(
            Long p,
            List<Long> ids) {

        return tx.execute(s -> {

            var lista = galeria(p, true);

            Map<Long, ImagenProductoModel> porId = new HashMap<>();

            lista.forEach(i ->
                    porId.put(i.getIdImagen(), i)
            );

            if (ids.size() != lista.size()
                    || !porId.keySet().equals(new HashSet<>(ids))) {

                throw new ReglaNegocioException(
                        "Incluye cada imagen de este producto exactamente una vez"
                );
            }

            return numerar(
                    ids.stream().map(porId::get).toList()
            );
        });
    }

    // ==========================================
    // ELIMINAR IMAGEN
    // ==========================================

    @Override
    public void eliminar(Long id) {

        Long p = producto(id);

        tx.executeWithoutResult(s -> {

            var lista = galeria(p, true);

            var i = buscar(lista, id);

            limpieza.retirar(p, i.getImagenPublicId());

            lista.remove(i);

            repo.delete(i);
            repo.flush();

            numerar(lista);
        });
    }

    // ==========================================
    // REORGANIZAR POSICIONES
    // ==========================================

    private List<ImagenDTO> numerar(
            List<ImagenProductoModel> lista) {

        int mayor = lista.stream()
                .mapToInt(ImagenProductoModel::getOrden)
                .max()
                .orElse(0);

        for (int n = 0; n < lista.size(); n++) {

            lista.get(n).setOrden(
                    Math.addExact(mayor, n + 1)
            );
        }

        repo.flush();

        for (int n = 0; n < lista.size(); n++) {

            lista.get(n).setOrden(n + 1);
        }

        repo.flush();

        return convertir(lista);
    }

    // ==========================================
    // CONVERTIR IMAGEN A DTO
    // ==========================================

    private ImagenDTO dto(
            ImagenProductoModel i,
            int orden) {

        return new ImagenDTO(
                i.getIdImagen(),
                i.getIdProducto(),
                i.getUrlImagen(),
                i.getTextoAlternativo(),
                i.getIdValor(),
                orden,
                orden == 1
        );
    }

    private List<ImagenDTO> convertir(
            List<ImagenProductoModel> lista) {

        List<ImagenDTO> resultado = new ArrayList<>();

        for (var i : lista) {

            resultado.add(dto(i, resultado.size() + 1));
        }

        return resultado;
    }

    // ==========================================
    // IMAGENES PRINCIPALES DEL CATALOGO
    // ==========================================

    @Override
    public PaginaDTO<ImagenDTO.Tarjeta> portadas(
            PaginaDTO<ProductoPublicoDTO> pagina) {

        Map<Long, ImagenProductoModel> mapa = new HashMap<>();

        var ids = pagina.contenido()
                .stream()
                .map(ProductoPublicoDTO::idProducto)
                .toList();

        if (!ids.isEmpty()) {

            repo.visibles(ids).forEach(i ->
                    mapa.putIfAbsent(i.getIdProducto(), i)
            );
        }

        var filas = pagina.contenido()
                .stream()
                .map(p -> {

                    var i = mapa.get(p.idProducto());

                    return new ImagenDTO.Tarjeta(
                            p,
                            i == null ? null : i.getUrlImagen(),
                            i == null ? null : i.getTextoAlternativo()
                    );
                })
                .toList();

        return new PaginaDTO<>(
                filas,
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
    }

    // ==========================================
    // DETALLE PUBLICO CON GALERIA
    // ==========================================

    @Override
    public ImagenDTO.Detalle detalle(
            ProductoDetalleDTO ficha) {

        var fotos = convertir(
                repo.visibles(
                        List.of(ficha.producto().idProducto())
                )
        );

        return new ImagenDTO.Detalle(
                ficha,
                fotos.isEmpty()
                        ? null
                        : fotos.getFirst().urlImagen(),
                fotos
        );
    }
}

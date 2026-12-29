package backend.karinitos.service.impl;

import backend.karinitos.dto.presentaciones.*;
import backend.karinitos.dto.productos.PaginaDTO;
import backend.karinitos.exception.*;
import backend.karinitos.model.*;
import backend.karinitos.repository.PresentacionesRepository;
import backend.karinitos.service.*;

import jakarta.persistence.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

import java.util.*;

import static backend.karinitos.service.impl.ReglasPresentacion.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PresentacionesServiceImpl implements PresentacionesService {

    private final PresentacionesRepository repo;
    private final ProductosService productos;
    private final EntityManager em;

    // ==========================================
    // REGISTRAR PRESENTACION
    // ==========================================

    @Override
    @Transactional
    public PresentacionResponseDTO registrar(PresentacionRegistroDTO dto) {

        return guardar(List.of(dto), null).getFirst();
    }

    // ==========================================
    // REGISTRAR PRESENTACIONES POR LOTE
    // ==========================================

    @Override
    @Transactional
    public List<PresentacionResponseDTO> registrarLote(PresentacionLoteDTO dto) {

        return guardar(dto.presentaciones(), null);
    }

    // ==========================================
    // MODIFICAR PRESENTACION
    // ==========================================

    @Override
    @Transactional
    public PresentacionResponseDTO actualizar(
            Long id,
            PresentacionRegistroDTO dto) {

        Long producto = repo.productoDe(id).orElseThrow(this::ausente);

        if (!producto.equals(dto.idProducto())) {
            throw new ReglaNegocioException(
                    "La presentación no puede cambiar de producto");
        }

        return guardar(List.of(dto), id).getFirst();
    }

    // ==========================================
    // PROCESAMIENTO DE REGISTROS
    // ==========================================

    private List<PresentacionResponseDTO> guardar(
            List<PresentacionRegistroDTO> lote,
            Long editar) {

        Long id = lote.getFirst().idProducto();

        var p = bloquear(id);

        verificarProducto(p);

        Set<String> manuales = new HashSet<>();
        Set<Long> solicitados = new TreeSet<>();

        for (var d : lote) {

            if (!id.equals(d.idProducto())) {
                throw new PresentacionInvalidaException(
                        "Usa un solo producto por lote");
            }

            String codigo = identificador(d.codigo(), true);

            if (codigo != null && !manuales.add(codigo)) {
                throw new ReglaNegocioException(
                        "SKU repetido en el lote");
            }

            solicitados.addAll(d.valores());
        }

        var disponibles = cargar(solicitados);

        Set<Set<Long>> ocupadas = new HashSet<>();

        for (var v : repo.findByProducto_IdProductoOrderByIdPresentacionAsc(id)) {

            if (!v.getIdPresentacion().equals(editar)) {
                ocupadas.add(ids(v.getValores()));
            }
        }

        List<PresentacionResponseDTO> resultado = new ArrayList<>();

        for (var d : lote) {

            Set<Long> seleccion = new LinkedHashSet<>(d.valores());

            if (seleccion.size() != d.valores().size()) {
                throw new ReglaNegocioException(
                        "ID de valor repetido");
            }

            var opciones = seleccion.stream()
                    .map(disponibles::get)
                    .toList();

            validarOpciones(opciones);

            reservar(ocupadas, seleccion);

            var v = editar == null
                    ? new PresentacionesProductoModel()
                    : obtener(editar);

            String nombre = limpiar(d.nombre());

            if (nombre == null) {
                throw new PresentacionInvalidaException(
                        "Nombre obligatorio");
            }

            String codigo = identificador(d.codigo(), true);

            if (codigo == null) {

                codigo = editar == null
                        ? generarSku(p, manuales)
                        : v.getCodigo();
            }

            v.setProducto(p);
            v.setCodigo(codigo);
            v.setNombre(nombre);
            v.setPrecioOriginal(d.precioOriginal());
            v.setStockMinimo(d.stockMinimo());
            v.setCodigoBarras(identificador(d.codigoBarras(), false));

            v.getValores().clear();
            v.getValores().addAll(opciones);

            resultado.add(respuesta(repo.saveAndFlush(v)));
        }

        return resultado;
    }

    // ==========================================
    // CARGAR VALORES DE ATRIBUTOS
    // ==========================================

    private Map<Long, ValoresAtributoModel> cargar(Set<Long> solicitados) {

        Map<Long, ValoresAtributoModel> porId = new HashMap<>();

        if (!solicitados.isEmpty()) {

            for (var v : repo.opciones(solicitados)) {
                porId.put(v.getIdValor(), v);
            }

            if (porId.size() != solicitados.size()) {
                throw new RecursoNoEncontradoException(
                        "Uno o más valores no existen");
            }
        }

        return porId;
    }

    // ==========================================
    // GENERAR SKU AUTOMATICAMENTE
    // ==========================================

    private String generarSku(ProductosModel p, Set<String> manuales) {

        String prefijo = prefijo(p.getCategoria().getNombre());

        String sku;

        do {

            sku = String.format(
                    Locale.ROOT,
                    "%s-%06d",
                    prefijo,
                    repo.siguienteSku());

        } while (manuales.contains(sku) || repo.existsByCodigoIgnoreCase(sku));

        return sku;
    }

    // ==========================================
    // LISTAR PRESENTACIONES
    // ==========================================

    @Override
    public PaginaDTO<PresentacionResponseDTO> listar(
            int pagina,
            int tamano) {

        if (pagina < 0 || tamano < 1 || tamano > 100
                || (long) pagina * tamano > Integer.MAX_VALUE) {

            throw new PresentacionInvalidaException(
                    "Página inválida o tamaño fuera de 1 a 100");
        }

        var page = repo.ids(PageRequest.of(pagina, tamano));

        List<PresentacionResponseDTO> contenido = page.isEmpty()
                ? List.of()
                : repo.findByIdPresentacionInOrderByIdPresentacionDesc(
                        page.getContent())
                        .stream()
                        .map(this::respuesta)
                        .toList();

        return new PaginaDTO<>(
                contenido,
                pagina,
                tamano,
                page.getTotalElements(),
                page.getTotalPages());
    }

    // ==========================================
    // BUSCAR POR ID
    // ==========================================

    @Override
    public PresentacionResponseDTO buscarPorId(Long id) {

        return respuesta(obtener(id));
    }

    // ==========================================
    // LISTAR POR PRODUCTO
    // ==========================================

    @Override
    public List<PresentacionResponseDTO> porProducto(Long id) {

        if (em.find(ProductosModel.class, id) == null) {
            throw new RecursoNoEncontradoException(
                    "Producto no encontrado");
        }

        return repo.findByProducto_IdProductoOrderByIdPresentacionAsc(id)
                .stream()
                .map(this::respuesta)
                .toList();
    }

    // ==========================================
    // BUSCAR POR SKU
    // ==========================================

    @Override
    public PresentacionResponseDTO porCodigo(String codigo) {

        return respuesta(
                repo.findByCodigoIgnoreCase(codigo)
                        .orElseThrow(this::ausente));
    }

    // ==========================================
    // BUSCAR POR CODIGO DE BARRAS
    // ==========================================

    @Override
    public PresentacionResponseDTO porBarras(String barras) {

        return respuesta(
                repo.findByCodigoBarras(barras)
                        .orElseThrow(this::ausente));
    }

    // ==========================================
    // CAMBIAR ESTADO
    // ==========================================

    @Override
    @Transactional
    public PresentacionResponseDTO cambiarEstado(
            Long id,
            PresentacionEstadoDTO dto) {

        var p = bloquear(
                repo.productoDe(id).orElseThrow(this::ausente));

        var v = obtener(id);

        if (dto.activo() && !v.isActivo()) {

            verificarProducto(p);

            validarOpciones(
                    cargar(ids(v.getValores())).values());
        }

        v.setActivo(dto.activo());

        return respuesta(v);
    }

    // ==========================================
    // CAMBIAR PRECIO
    // ==========================================

    @Override
    @Transactional
    public PresentacionResponseDTO cambiarPrecio(
            Long id,
            PresentacionPrecioDTO dto) {

        bloquear(repo.productoDe(id).orElseThrow(this::ausente));

        var v = obtener(id);

        v.setPrecioOriginal(dto.precioOriginal());

        return respuesta(v);
    }

    // ==========================================
    // DETALLE PUBLICO DEL PRODUCTO
    // ==========================================

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ProductoDetalleDTO detallePublico(String slug) {

        var p = productos.buscarPorSlug(slug);

        var precios = new HashMap<Long, PrecioCatalogoModel>();

        em.createQuery("""
                FROM PrecioCatalogoModel v
                WHERE v.idProducto = :id
                """, PrecioCatalogoModel.class)
                .setParameter("id", p.idProducto())
                .getResultList()
                .forEach(v -> precios.put(v.getIdPresentacion(), v));

        var opciones = repo
                .findByProducto_IdProductoOrderByIdPresentacionAsc(
                        p.idProducto())
                .stream()
                .filter(v -> precios.containsKey(v.getIdPresentacion()))
                .map(v -> {

                    var precio = precios.get(v.getIdPresentacion());

                    var fin = precio.getPrecioFinal();

                    return new PresentacionPublicaDTO(
                            v.getIdPresentacion(),
                            v.getCodigo(),
                            v.getNombre(),
                            v.getPrecioOriginal(),
                            valores(v),
                            precio.getDisponible() > 0,
                            fin,
                            v.getPrecioOriginal().subtract(fin));
                })
                .toList();

        return new ProductoDetalleDTO(p, opciones);
    }

    // ==========================================
    // BLOQUEO PARA REGISTROS SIMULTANEOS
    // ==========================================

    private ProductosModel bloquear(Long id) {

        var p = em.find(
                ProductosModel.class,
                id,
                LockModeType.PESSIMISTIC_WRITE);

        if (p == null) {
            throw new RecursoNoEncontradoException(
                    "Producto no encontrado");
        }

        return p;
    }

    // ==========================================
    // VALIDAR PRODUCTO Y CATEGORIA
    // ==========================================

    private void verificarProducto(ProductosModel p) {

        if (!p.isActivo()
                || !Boolean.TRUE.equals(p.getCategoria().getActivo())) {

            throw new ReglaNegocioException(
                    "El producto o la categoría están inactivos");
        }
    }

    // ==========================================
    // OBTENER PRESENTACION
    // ==========================================

    private PresentacionesProductoModel obtener(Long id) {

        return repo.findById(id).orElseThrow(this::ausente);
    }

    private RecursoNoEncontradoException ausente() {

        return new RecursoNoEncontradoException(
                "Presentación no encontrada");
    }

    // ==========================================
    // CONVERTIR VALORES A DTO
    // ==========================================

    private List<OpcionDTO> valores(PresentacionesProductoModel v) {

        return v.getValores()
                .stream()
                .map(x -> new OpcionDTO(
                        x.getAtributo().getIdAtributo(),
                        x.getAtributo().getNombre(),
                        x.getIdValor(),
                        x.getValor()))
                .sorted(Comparator.comparing(OpcionDTO::idAtributo))
                .toList();
    }

    // ==========================================
    // CONVERTIR PRESENTACION A DTO
    // ==========================================

    private PresentacionResponseDTO respuesta(
            PresentacionesProductoModel v) {

        return new PresentacionResponseDTO(
                v.getIdPresentacion(),
                v.getProducto().getIdProducto(),
                v.getCodigo(),
                v.getNombre(),
                v.getPrecioOriginal(),
                v.getStockMinimo(),
                v.getCodigoBarras(),
                v.isActivo(),
                valores(v));
    }
}

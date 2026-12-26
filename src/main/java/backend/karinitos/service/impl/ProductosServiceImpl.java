package backend.karinitos.service.impl;

import backend.karinitos.dto.productos.*;
import backend.karinitos.exception.*;
import backend.karinitos.model.*;
import backend.karinitos.repository.*;
import backend.karinitos.service.ProductosService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductosServiceImpl implements ProductosService {

    private final ProductosRepository productos;
    private final CategoriasRepository categorias;

    // =====================================================
    // REGISTRAR PRODUCTO
    // =====================================================

    @Override
    @Transactional
    public ProductoResponseDTO registrar(ProductoRegistroDTO dto) {

        var p = new ProductosModel();

        asignar(p, dto.idCategoria(), dto.nombre(), dto.descripcion(),
                dto.metaTitulo(), dto.metaDescripcion());

        String slug = generarSlug(p.getNombre());

        if (productos.existsBySlug(slug)) {
            throw new ReglaNegocioException("El enlace " + slug + " ya está en uso");
        }

        p.setSlug(slug);
        p.setDestacado(Boolean.TRUE.equals(dto.destacado()));

        return guardar(p);
    }

    // =====================================================
    // LISTAR PRODUCTOS
    // =====================================================

    @Override
    public PaginaDTO<ProductoResponseDTO> listar(ConsultaProductosDTO consulta) {

        var pagina = productos.findByNombreContainingIgnoreCaseOrderByIdProductoDesc(
                consulta.buscar(),
                consulta.solicitud()
        );

        return PaginaDTO.de(pagina.map(this::respuesta));
    }

    // =====================================================
    // BUSCAR PRODUCTO POR ID
    // =====================================================

    @Override
    public ProductoResponseDTO buscarPorId(Long id) {
        return respuesta(obtener(id));
    }

    // =====================================================
    // ACTUALIZAR PRODUCTO
    // =====================================================

    @Override
    @Transactional
    public ProductoResponseDTO actualizar(Long id, ProductoUpdateDTO dto) {

        var p = obtener(id);

        asignar(p, dto.idCategoria(), dto.nombre(), dto.descripcion(),
                dto.metaTitulo(), dto.metaDescripcion());

        return guardar(p);
    }

    // =====================================================
    // ACTIVAR O DESACTIVAR PRODUCTO
    // =====================================================

    @Override
    @Transactional
    public ProductoResponseDTO cambiarEstado(Long id, ProductoEstadoDTO dto) {

        var p = obtener(id);

        if (dto.activo()) {
            verificarActiva(p.getCategoria());
        }

        p.setActivo(dto.activo());

        return guardar(p);
    }

    // =====================================================
    // CAMBIAR PRODUCTO DESTACADO
    // =====================================================

    @Override
    @Transactional
    public ProductoResponseDTO cambiarDestacado(Long id, ProductoDestacadoDTO dto) {

        var p = obtener(id);

        p.setDestacado(dto.destacado());

        return guardar(p);
    }

    // =====================================================
    // CATÁLOGO PÚBLICO
    // =====================================================

    @Override
    public PaginaDTO<ProductoPublicoDTO> catalogo(
            ConsultaProductosDTO consulta,
            boolean destacados,
            String categoria) {

        return PaginaDTO.de(productos.catalogo(
                consulta.buscar(),
                destacados,
                categoria,
                null,
                consulta.solicitud()
        ));
    }

    // =====================================================
    // BUSCAR PRODUCTO PÚBLICO POR SLUG
    // =====================================================

    @Override
    public ProductoPublicoDTO buscarPorSlug(String slug) {

        return productos.catalogo("", false, null, slug, PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElseThrow(this::noEncontrado);
    }

    // =====================================================
    // MÉTODOS AUXILIARES
    // =====================================================

    private ProductosModel obtener(Long id) {
        return productos.findById(id).orElseThrow(this::noEncontrado);
    }

    private RecursoNoEncontradoException noEncontrado() {
        return new RecursoNoEncontradoException("Producto no encontrado");
    }

    private void verificarActiva(CategoriasModel categoria) {

        if (!Boolean.TRUE.equals(categoria.getActivo())) {
            throw new ReglaNegocioException("La categoría está inactiva");
        }
    }

    private void asignar(
            ProductosModel p,
            Long idCategoria,
            String nombre,
            String descripcion,
            String metaTitulo,
            String metaDescripcion) {

        var c = categorias.findById(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Categoría no encontrada"
                ));

        verificarActiva(c);

        String limpio = nombre.replaceAll("(?U)\\s+", " ").strip();

        if (limpio.codePoints().noneMatch(Character::isLetterOrDigit)) {
            throw new ProductoInvalidoException(
                    "El nombre debe contener letras o números"
            );
        }

        p.setCategoria(c);
        p.setNombre(limpio);
        p.setDescripcion(opcional(descripcion));

        // Generación automática del título SEO

        p.setMetaTitulo(opcional(metaTitulo) == null
                ? limpio
                : metaTitulo.strip());

        // Generación automática de la descripción SEO

        String texto = opcional(metaDescripcion);

        if (texto == null) {
            texto = p.getDescripcion() == null
                    ? limpio
                    : p.getDescripcion();
        }

        int limite = Math.min(320, texto.codePointCount(0, texto.length()));

        p.setMetaDescripcion(
                texto.substring(0, texto.offsetByCodePoints(0, limite))
        );
    }

    private String opcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }

    // =====================================================
    // GENERAR SLUG
    // =====================================================

    private String generarSlug(String nombre) {

        String slug = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (slug.isEmpty()) {
            throw new ProductoInvalidoException(
                    "Usa alguna letra latina o número en el nombre"
            );
        }

        return slug.equals("destacados") ? "producto-destacados" : slug;
    }

    // =====================================================
    // GUARDAR PRODUCTO
    // =====================================================

    private ProductoResponseDTO guardar(ProductosModel p) {
        return respuesta(productos.saveAndFlush(p));
    }

    // =====================================================
    // CONVERTIR ENTIDAD A DTO
    // =====================================================

    private ProductoResponseDTO respuesta(ProductosModel p) {

        var c = p.getCategoria();

        return new ProductoResponseDTO(
                p.getIdProducto(),
                c.getIdCategoria(),
                c.getNombre(),
                p.getNombre(),
                p.getSlug(),
                p.getDescripcion(),
                p.isDestacado(),
                p.isActivo(),
                p.getMetaTitulo(),
                p.getMetaDescripcion(),
                p.getFechaRegistro(),
                p.getFechaActualizacion()
        );
    }
}
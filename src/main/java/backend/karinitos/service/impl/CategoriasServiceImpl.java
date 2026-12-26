package backend.karinitos.service.impl;

import backend.karinitos.dto.categorias.*;
import backend.karinitos.exception.*;
import backend.karinitos.model.CategoriasModel;
import backend.karinitos.repository.CategoriasRepository;
import backend.karinitos.service.CategoriasService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriasServiceImpl implements CategoriasService {

    private final CategoriasRepository repo;

    // ==========================================
    // LISTAR TODAS LAS CATEGORÍAS
    // ==========================================

    @Override
    public List<CategoriaResponseDTO> listar() {

        return repo.findAllByOrderByOrdenAscIdCategoriaAsc()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    // ==========================================
    // BUSCAR CATEGORÍA POR ID
    // ==========================================

    @Override
    public CategoriaResponseDTO buscarPorId(Long id) {

        return convertirDTO(obtener(id));
    }

    // ==========================================
    // REGISTRAR CATEGORÍA
    // ==========================================

    @Override
    @Transactional
    public CategoriaResponseDTO registrar(
            CategoriaRegistroDTO dto) {

        CategoriasModel categoria = new CategoriasModel();

        asignarDatos(
                categoria,
                dto.nombre(),
                dto.descripcion(),
                dto.imagenUrl(),
                dto.orden());

        // Generar slug automáticamente
        String slug = generarSlug(categoria.getNombre());

        // Validar slug duplicado
        if (repo.existsBySlug(slug)) {

            throw new ReglaNegocioException(
                    "Ya existe el enlace " + slug
                            + ". Elige otro nombre");
        }

        categoria.setSlug(slug);

        return convertirDTO(
                repo.saveAndFlush(categoria));
    }

    // ==========================================
    // ACTUALIZAR CATEGORÍA
    // ==========================================

    @Override
    @Transactional
    public CategoriaResponseDTO actualizar(
            Long id,
            CategoriaUpdateDTO dto) {

        CategoriasModel categoria = obtener(id);

        asignarDatos(
                categoria,
                dto.nombre(),
                dto.descripcion(),
                dto.imagenUrl(),
                dto.orden());

        // Conservamos el slug original para mantener
        // los enlaces compartidos anteriormente.

        return convertirDTO(
                repo.saveAndFlush(categoria));
    }

    // ==========================================
    // CAMBIAR ESTADO
    // ==========================================

    @Override
    @Transactional
    public CategoriaResponseDTO cambiarEstado(
            Long id,
            CategoriaEstadoDTO dto) {

        CategoriasModel categoria = obtener(id);

        categoria.setActivo(dto.activo());

        return convertirDTO(
                repo.saveAndFlush(categoria));
    }

    // ==========================================
    // CAMBIAR ORDEN
    // ==========================================

    @Override
    @Transactional
    public CategoriaResponseDTO cambiarOrden(
            Long id,
            CategoriaOrdenDTO dto) {

        CategoriasModel categoria = obtener(id);

        categoria.setOrden(dto.orden());

        return convertirDTO(
                repo.saveAndFlush(categoria));
    }

    // ==========================================
    // LISTAR CATEGORÍAS ACTIVAS
    // ==========================================

    @Override
    public List<CategoriaResponseDTO> listarActivas() {

        return repo.findByActivoTrueOrderByOrdenAscIdCategoriaAsc()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    // ==========================================
    // BUSCAR CATEGORÍA ACTIVA MEDIANTE SLUG
    // ==========================================

    @Override
    public CategoriaResponseDTO buscarActivaPorSlug(
            String slug) {

        return repo.findBySlugAndActivoTrue(slug)
                .map(this::convertirDTO)
                .orElseThrow(this::noEncontrada);
    }

    // ==========================================
    // OBTENER ENTIDAD POR ID
    // ==========================================

    private CategoriasModel obtener(Long id) {

        return repo.findById(id)
                .orElseThrow(this::noEncontrada);
    }

    // ==========================================
    // EXCEPCIÓN DE CATEGORÍA NO ENCONTRADA
    // ==========================================

    private RecursoNoEncontradoException noEncontrada() {

        return new RecursoNoEncontradoException(
                "Categoría no encontrada");
    }

    // ==========================================
    // VALIDAR Y ASIGNAR DATOS
    // ==========================================

    private void asignarDatos(
            CategoriasModel categoria,
            String nombre,
            String descripcion,
            String imagenUrl,
            Integer orden) {

        // Eliminar espacios innecesarios
        String limpio = nombre
                .replaceAll("(?U)\\s+", " ")
                .strip();

        Long id = categoria.getIdCategoria();

        // Validar duplicados en registro y modificación
        boolean repetido = id == null
                ? repo.existsByNombreIgnoreCase(limpio)
                : repo.existsByNombreIgnoreCaseAndIdCategoriaNot(
                        limpio,
                        id);

        if (repetido) {

            throw new ReglaNegocioException(
                    "Ya existe una categoría con ese nombre");
        }

        // Evitar nombres compuestos únicamente por símbolos
        if (limpio.codePoints()
                .noneMatch(Character::isLetterOrDigit)) {

            throw new CategoriaInvalidaException(
                    "El nombre requiere al menos una letra o número");
        }

        categoria.setNombre(limpio);

        categoria.setDescripcion(
                opcional(descripcion));

        if (imagenUrl != null) {
            throw new CategoriaInvalidaException(
                    "Usa PUT /api/categorias/{id}/imagen para subir la portada");
        }

        if (orden != null) {
            categoria.setOrden(orden);
        }
    }

    // ==========================================
    // GENERAR SLUG AUTOMÁTICAMENTE
    // ==========================================

    private String generarSlug(String nombre) {
        String slug = Normalizer
                .normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (slug.isEmpty()) {

            throw new CategoriaInvalidaException(
                    "Usa alguna letra latina o número "
                            + "para generar el enlace");
        }

        return slug;
    }

    // ==========================================
    // NORMALIZAR CAMPOS OPCIONALES
    // ==========================================

    private String opcional(String texto) {

        return texto == null || texto.isBlank()
                ? null
                : texto.strip();
    }

    // ==========================================
    // CONVERTIR ENTIDAD A DTO
    // ==========================================

    private CategoriaResponseDTO convertirDTO(
            CategoriasModel c) {

        return new CategoriaResponseDTO(
                c.getIdCategoria(),
                c.getNombre(),
                c.getSlug(),
                c.getDescripcion(),
                c.getImagenUrl(),
                c.getOrden(),
                c.getActivo());
    }
}

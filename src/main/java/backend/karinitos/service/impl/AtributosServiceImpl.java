package backend.karinitos.service.impl;

import backend.karinitos.dto.atributos.*;
import backend.karinitos.exception.*;
import backend.karinitos.model.*;
import backend.karinitos.repository.*;
import backend.karinitos.service.AtributosService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AtributosServiceImpl implements AtributosService {

    private final AtributosRepository atributos;
    private final ValoresAtributoRepository valores;

    // =====================================================
    // REGISTRAR ATRIBUTO CON SUS VALORES
    // =====================================================

    @Override
    @Transactional
    public AtributoResponseDTO registrar(AtributoRegistroDTO dto) {

        String nombre = limpiar(dto.nombre());

        if (atributos.existsByNombreIgnoreCase(nombre)) {
            throw nombreRepetido();
        }

        var a = new AtributosModel();

        a.setNombre(nombre);

        atributos.saveAndFlush(a);

        if (dto.valores() != null && !dto.valores().isEmpty()) {
            insertar(a, dto.valores());
        }

        return respuesta(a, false);
    }

    // =====================================================
    // LISTAR ATRIBUTOS
    // =====================================================

    @Override
    public List<AtributoResponseDTO> listar(boolean soloActivos) {

        return atributos.findAllByOrderByIdAtributoAsc()
                .stream()
                .filter(a -> !soloActivos || a.isActivo())
                .map(a -> respuesta(a, soloActivos))
                .toList();
    }

    // =====================================================
    // BUSCAR ATRIBUTO POR ID
    // =====================================================

    @Override
    public AtributoResponseDTO buscarPorId(Long id) {
        return respuesta(obtener(id), false);
    }

    // =====================================================
    // MODIFICAR ATRIBUTO
    // =====================================================

    @Override
    @Transactional
    public AtributoResponseDTO actualizar(Long id, AtributoUpdateDTO dto) {

        var a = bloquear(id);

        String nombre = limpiar(dto.nombre());

        if (atributos.existsByNombreIgnoreCaseAndIdAtributoNot(nombre, id)) {
            throw nombreRepetido();
        }

        a.setNombre(nombre);

        return respuesta(a, false);
    }

    // =====================================================
    // ACTIVAR O DESACTIVAR ATRIBUTO
    // =====================================================

    @Override
    @Transactional
    public AtributoResponseDTO cambiarEstado(Long id, AtributoEstadoDTO dto) {

        var a = bloquear(id);

        a.setActivo(dto.activo());

        return respuesta(a, false);
    }

    // =====================================================
    // AGREGAR VALORES A UN ATRIBUTO
    // =====================================================

    @Override
    @Transactional
    public List<ValorResponseDTO> agregarValores(Long id, ValoresRegistroDTO dto) {

        var a = bloquear(id);

        verificarActivo(a);

        return insertar(a, dto.valores());
    }

    // =====================================================
    // LISTAR VALORES DE UN ATRIBUTO
    // =====================================================

    @Override
    public List<ValorResponseDTO> listarValores(Long id, boolean soloActivos) {
        return opciones(obtener(id), soloActivos);
    }

    // =====================================================
    // MODIFICAR VALOR
    // =====================================================

    @Override
    @Transactional
    public ValorResponseDTO actualizarValor(
            Long id,
            Long idValor,
            ValorUpdateDTO dto) {

        var a = bloquear(id);
        var v = obtenerValor(a, idValor);

        String texto = limpiar(dto.valor());

        boolean repetido = a.getValores()
                .stream()
                .anyMatch(x ->
                        !x.getIdValor().equals(idValor)
                        && clave(x.getValor()).equals(clave(texto))
                );

        if (repetido) {
            throw valorRepetido();
        }

        v.setValor(texto);

        return valorDTO(v);
    }

    // =====================================================
    // ACTIVAR O DESACTIVAR VALOR
    // =====================================================

    @Override
    @Transactional
    public ValorResponseDTO cambiarEstadoValor(
            Long id,
            Long idValor,
            AtributoEstadoDTO dto) {

        var v = obtenerValor(bloquear(id), idValor);

        v.setActivo(dto.activo());

        return valorDTO(v);
    }

    // =====================================================
    // REGISTRAR MÚLTIPLES VALORES
    // =====================================================

    private List<ValorResponseDTO> insertar(
            AtributosModel a,
            List<String> textos) {

        Set<String> usados = new HashSet<>();

        a.getValores().forEach(v -> usados.add(clave(v.getValor())));

        List<ValoresAtributoModel> nuevos = new ArrayList<>();

        for (String texto : textos) {

            String limpio = limpiar(texto);

            if (!usados.add(clave(limpio))) {
                throw valorRepetido();
            }

            var v = new ValoresAtributoModel();

            v.setAtributo(a);
            v.setValor(limpio);

            nuevos.add(v);
        }

        var guardados = valores.saveAllAndFlush(nuevos);

        a.getValores().addAll(guardados);

        return guardados.stream()
                .map(this::valorDTO)
                .toList();
    }

    // =====================================================
    // OBTENER ATRIBUTO
    // =====================================================

    private AtributosModel obtener(Long id) {
        return atributos.findById(id).orElseThrow(this::ausente);
    }

    private AtributosModel bloquear(Long id) {
        return atributos.bloquear(id).orElseThrow(this::ausente);
    }

    // =====================================================
    // OBTENER VALOR Y VERIFICAR PERTENENCIA
    // =====================================================

    private ValoresAtributoModel obtenerValor(
            AtributosModel a,
            Long idValor) {

        var v = valores.findByIdValorAndAtributo_IdAtributo(
                idValor,
                a.getIdAtributo()
        ).orElseThrow(() -> new RecursoNoEncontradoException(
                "Valor no encontrado en ese atributo"
        ));

        verificarActivo(a);

        return v;
    }

    // =====================================================
    // VALIDAR ESTADO DEL ATRIBUTO
    // =====================================================

    private void verificarActivo(AtributosModel a) {

        if (!a.isActivo()) {
            throw new ReglaNegocioException("El atributo está inactivo");
        }
    }

    // =====================================================
    // NORMALIZAR TEXTOS
    // =====================================================

    private String limpiar(String texto) {

        if (texto == null) {
            throw new AtributoInvalidoException("Falta el texto");
        }

        String limpio = Normalizer.normalize(texto, Normalizer.Form.NFC)
                .replaceAll("(?U)\\s+", " ")
                .strip();

        if (limpio.isEmpty() || limpio.indexOf(0) >= 0) {
            throw new AtributoInvalidoException("Texto vacío o inválido");
        }

        return limpio;
    }

    private String clave(String texto) {
        return limpiar(texto).toLowerCase(Locale.ROOT);
    }

    // =====================================================
    // EXCEPCIONES
    // =====================================================

    private RecursoNoEncontradoException ausente() {
        return new RecursoNoEncontradoException("Atributo no encontrado");
    }

    private ReglaNegocioException nombreRepetido() {
        return new ReglaNegocioException(
                "Ya existe un atributo con ese nombre"
        );
    }

    private ReglaNegocioException valorRepetido() {
        return new ReglaNegocioException(
                "Valor repetido en el atributo o en la solicitud"
        );
    }

    // =====================================================
    // CONVERTIR ENTIDADES A DTO
    // =====================================================

    private AtributoResponseDTO respuesta(
            AtributosModel a,
            boolean soloActivos) {

        return new AtributoResponseDTO(
                a.getIdAtributo(),
                a.getNombre(),
                a.isActivo(),
                opciones(a, soloActivos)
        );
    }

    private List<ValorResponseDTO> opciones(
            AtributosModel a,
            boolean soloActivos) {

        if (soloActivos && !a.isActivo()) {
            return List.of();
        }

        return a.getValores()
                .stream()
                .filter(v -> !soloActivos || v.isActivo())
                .map(this::valorDTO)
                .toList();
    }

    private ValorResponseDTO valorDTO(ValoresAtributoModel v) {

        return new ValorResponseDTO(
                v.getIdValor(),
                v.getValor(),
                v.isActivo()
        );
    }
}

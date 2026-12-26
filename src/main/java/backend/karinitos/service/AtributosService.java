package backend.karinitos.service;

import backend.karinitos.dto.atributos.*;

import java.util.List;

public interface AtributosService {

    // ATRIBUTOS

    AtributoResponseDTO registrar(AtributoRegistroDTO dto);

    List<AtributoResponseDTO> listar(boolean soloActivos);

    AtributoResponseDTO buscarPorId(Long id);

    AtributoResponseDTO actualizar(Long id, AtributoUpdateDTO dto);

    AtributoResponseDTO cambiarEstado(Long id, AtributoEstadoDTO dto);

    // VALORES DE ATRIBUTOS

    List<ValorResponseDTO> agregarValores(Long id, ValoresRegistroDTO dto);

    List<ValorResponseDTO> listarValores(Long id, boolean soloActivos);

    ValorResponseDTO actualizarValor(
            Long id,
            Long idValor,
            ValorUpdateDTO dto
    );

    ValorResponseDTO cambiarEstadoValor(
            Long id,
            Long idValor,
            AtributoEstadoDTO dto
    );
}
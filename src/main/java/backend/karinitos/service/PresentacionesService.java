package backend.karinitos.service;

import backend.karinitos.dto.presentaciones.*;
import backend.karinitos.dto.productos.PaginaDTO;

import java.util.List;

public interface PresentacionesService {

    PresentacionResponseDTO registrar(PresentacionRegistroDTO dto);

    List<PresentacionResponseDTO> registrarLote(PresentacionLoteDTO dto);

    PaginaDTO<PresentacionResponseDTO> listar(int pagina, int tamano);

    PresentacionResponseDTO buscarPorId(Long id);

    List<PresentacionResponseDTO> porProducto(Long idProducto);

    PresentacionResponseDTO porCodigo(String codigo);

    PresentacionResponseDTO porBarras(String barras);

    PresentacionResponseDTO actualizar(Long id, PresentacionRegistroDTO dto);

    PresentacionResponseDTO cambiarEstado(Long id, PresentacionEstadoDTO dto);

    PresentacionResponseDTO cambiarPrecio(Long id, PresentacionPrecioDTO dto);

    ProductoDetalleDTO detallePublico(String slug);
}

package backend.karinitos.service;

import backend.karinitos.dto.descuentos.DescuentoDTO;
import backend.karinitos.dto.descuentos.DescuentoDTO.*;
import backend.karinitos.dto.imagenes.ImagenDTO;
import backend.karinitos.dto.productos.*;

import java.util.List;

public interface DescuentosService {

    DescuentoDTO registrar(Registro dto, String usuario);

    DescuentoDTO obtener(Long id);

    PaginaDTO<DescuentoDTO> listar(
            Long producto,
            String estado,
            int pagina,
            int tamano
    );

    DescuentoDTO desactivar(Long id, String usuario);

    List<Precio> precios(Long producto);

    PaginaDTO<ImagenDTO.Tarjeta> ofertas(
            ConsultaProductosDTO consulta
    );
}
package backend.karinitos.service;

import org.springframework.web.multipart.MultipartFile;

import backend.karinitos.dto.colecciones.ColeccionDTO;
import backend.karinitos.dto.colecciones.ColeccionDTO.Datos;
import backend.karinitos.dto.colecciones.ColeccionDTO.Detalle;
import backend.karinitos.dto.colecciones.ColeccionDTO.Productos;
import backend.karinitos.dto.colecciones.ColeccionDTO.Publica;
import backend.karinitos.dto.productos.ConsultaProductosDTO;
import backend.karinitos.dto.productos.PaginaDTO;

public interface ColeccionesService {

    ColeccionDTO crear(Datos datos);

    ColeccionDTO editar(Long id, Datos datos);

    ColeccionDTO estado(Long id, boolean activo);

    PaginaDTO<ColeccionDTO> listar(
            ConsultaProductosDTO q,
            Boolean activo,
            Boolean destacada
    );

    Detalle detalle(Long id);

    Detalle agregar(Long id, Productos productos);

    Detalle ordenar(Long id, Productos productos);

    Detalle retirar(Long id, Long producto);

    ColeccionDTO subir(Long id, MultipartFile archivo);

    ColeccionDTO quitarImagen(Long id);

    Publica publica(String slug, ConsultaProductosDTO q);
}
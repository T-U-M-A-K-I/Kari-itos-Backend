package backend.karinitos.service;

import backend.karinitos.dto.imagenes.ImagenDTO;
import backend.karinitos.dto.presentaciones.ProductoDetalleDTO;
import backend.karinitos.dto.productos.*;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImagenProductoService {

    List<ImagenDTO> subir(
            Long producto,
            List<MultipartFile> archivos,
            ImagenDTO.Info info
    );

    List<ImagenDTO> listar(Long producto);

    ImagenDTO reemplazar(Long id, MultipartFile archivo);

    ImagenDTO informacion(Long id, ImagenDTO.Info info);

    List<ImagenDTO> principal(Long id);

    List<ImagenDTO> ordenar(Long producto, List<Long> ids);

    void eliminar(Long id);

    PaginaDTO<ImagenDTO.Tarjeta> portadas(
            PaginaDTO<ProductoPublicoDTO> pagina
    );

    ImagenDTO.Detalle detalle(ProductoDetalleDTO ficha);
}
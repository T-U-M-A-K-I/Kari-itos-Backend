package backend.karinitos.dto.presentaciones;

import backend.karinitos.dto.productos.ProductoPublicoDTO;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

import java.util.List;

public record ProductoDetalleDTO(

    @JsonUnwrapped
    ProductoPublicoDTO producto,

    List<PresentacionPublicaDTO> presentaciones

) {}
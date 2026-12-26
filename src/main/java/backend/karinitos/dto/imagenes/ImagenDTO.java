package backend.karinitos.dto.imagenes;

import backend.karinitos.dto.presentaciones.ProductoDetalleDTO;
import backend.karinitos.dto.productos.ProductoPublicoDTO;

import com.fasterxml.jackson.annotation.*;

import jakarta.validation.constraints.*;

import java.util.List;

public record ImagenDTO(

    Long idImagen,
    Long idProducto,
    String urlImagen,
    String textoAlternativo,
    Long idValor,
    int orden,
    boolean principal

) {

    public record Info(

        @JsonProperty(required = true)
        @Size(max = 180, message = "máximo 180 caracteres")
        String textoAlternativo,

        @JsonProperty(required = true)
        @Positive(message = "debe ser positivo")
        Long idValor

    ) {}

    public record Orden(

        @NotEmpty(message = "envía la lista completa de imágenes")
        List<
            @NotNull(message = "ID obligatorio")
            @Positive(message = "ID inválido")
            Long
        > ids

    ) {}

    public record Tarjeta(

        @JsonUnwrapped
        ProductoPublicoDTO producto,

        String imagenUrl,

        String textoAlternativo

    ) {}

    public record Detalle(

        @JsonUnwrapped
        ProductoDetalleDTO producto,

        String imagenUrl,

        List<ImagenDTO> imagenes

    ) {}
}

package backend.karinitos.dto.colecciones;

import java.util.List;

import backend.karinitos.dto.imagenes.ImagenDTO;
import backend.karinitos.dto.productos.PaginaDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ColeccionDTO(
        Long idColeccion,
        String nombre,
        String slug,
        String descripcion,
        String imagenUrl,
        int orden,
        boolean destacada,
        boolean activo
) {

    public record Datos(

            @NotBlank
            @Size(max = 120)
            String nombre,

            String descripcion,

            @PositiveOrZero
            Integer orden,

            Boolean destacada

    ) {}

    public record Estado(

            @NotNull
            Boolean activo

    ) {}

    public record Productos(

            @NotEmpty
            List<@NotNull @Positive Long> ids

    ) {}

    public record Miembro(
            Long idProducto,
            String nombre,
            String slug,
            int orden,
            boolean activo
    ) {}

    public record Detalle(
            ColeccionDTO coleccion,
            List<Miembro> productos
    ) {}

    public record Publica(
            ColeccionDTO coleccion,
            PaginaDTO<ImagenDTO.Tarjeta> productos
    ) {}
}
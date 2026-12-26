package backend.karinitos.dto.productos;

import java.time.OffsetDateTime;

public record ProductoResponseDTO(

    Long idProducto,
    Long idCategoria,
    String nombreCategoria,
    String nombre,
    String slug,
    String descripcion,
    boolean destacado,
    boolean activo,
    String metaTitulo,
    String metaDescripcion,
    OffsetDateTime fechaRegistro,
    OffsetDateTime fechaActualizacion

) {}
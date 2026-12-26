package backend.karinitos.dto.productos;

import java.math.BigDecimal;

public record ProductoPublicoDTO(

    Long idProducto,
    String nombre,
    String slug,
    String descripcion,
    String nombreCategoria,
    String slugCategoria,
    boolean destacado,
    String metaTitulo,
    String metaDescripcion,
    BigDecimal precioDesde

) {}
package backend.karinitos.dto.productos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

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
        BigDecimal precioDesde,
        boolean disponible,

        BigDecimal precioOriginalDesde,
        String tipoDescuento,
        BigDecimal valorDescuento,
        OffsetDateTime finOferta

) {}
package backend.karinitos.dto.presentaciones;

import java.math.BigDecimal;
import java.util.List;

public record PresentacionResponseDTO(

    Long idPresentacion,
    Long idProducto,
    String codigo,
    String nombre,
    BigDecimal precioOriginal,
    int stockMinimo,
    String codigoBarras,
    boolean activo,
    List<OpcionDTO> valores

) {}
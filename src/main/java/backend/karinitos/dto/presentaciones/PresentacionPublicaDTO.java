package backend.karinitos.dto.presentaciones;

import java.math.BigDecimal;
import java.util.List;

public record PresentacionPublicaDTO(

        Long idPresentacion,
        String codigo,
        String nombre,
        BigDecimal precioOriginal,
        List<OpcionDTO> valores,
        boolean disponible,

        BigDecimal precioFinal,
        BigDecimal ahorro

) {}
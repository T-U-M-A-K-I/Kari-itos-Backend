package backend.karinitos.dto.descuentos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record DescuentoDTO(

        Long idDescuento,
        Long idProducto,
        Long idUsuario,
        String tipo,
        BigDecimal valor,
        OffsetDateTime fechaInicio,
        OffsetDateTime fechaFin,
        boolean activo,
        String motivo,
        OffsetDateTime fechaRegistro,
        OffsetDateTime fechaDesactivacion,
        Long idUsuarioDesactivacion,
        String estado

) {

    // ==========================================
    // REGISTRAR DESCUENTO
    // ==========================================

    public record Registro(

            @NotNull
            @Positive
            Long idProducto,

            @NotNull
            @Pattern(
                    regexp = "PORCENTAJE|MONTO_FIJO",
                    message = "Usa PORCENTAJE o MONTO_FIJO"
            )
            String tipo,

            @NotNull
            @Positive
            @Digits(integer = 10, fraction = 2)
            BigDecimal valor,

            OffsetDateTime fechaInicio,

            OffsetDateTime fechaFin,

            @Size(max = 200)
            String motivo

    ) {}

    // ==========================================
    // PRECIOS POR PRESENTACION
    // ==========================================

    public record Precio(

            Long idPresentacion,
            String nombre,
            BigDecimal precioOriginal,
            BigDecimal precioFinal,
            BigDecimal ahorro,
            boolean disponible

    ) {}
}
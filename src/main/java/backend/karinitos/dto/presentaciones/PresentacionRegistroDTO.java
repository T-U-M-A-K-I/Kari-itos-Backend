package backend.karinitos.dto.presentaciones;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record PresentacionRegistroDTO(

    @NotNull(message = "es obligatorio")
    @Positive(message = "debe ser positivo")
    Long idProducto,

    @Size(max = 60, message = "máximo 60 caracteres")
    String codigo,

    @NotBlank(message = "es obligatorio")
    @Size(max = 120, message = "máximo 120 caracteres")
    String nombre,

    @NotNull(message = "es obligatorio")
    @Positive(message = "debe ser positivo")
    @Digits(
        integer = 10,
        fraction = 2,
        message = "máximo 10 enteros y 2 decimales"
    )
    BigDecimal precioOriginal,

    @PositiveOrZero(message = "debe ser cero o mayor")
    Integer stockMinimo,

    @Size(max = 64, message = "máximo 64 caracteres")
    String codigoBarras,

    List<
        @NotNull(message = "es obligatorio")
        @Positive(message = "debe ser positivo")
        Long
    > valores

) {
    public PresentacionRegistroDTO {

        if (valores == null) {
            valores = List.of();
        }

        if (stockMinimo == null) {
            stockMinimo = 0;
        }
    }
}
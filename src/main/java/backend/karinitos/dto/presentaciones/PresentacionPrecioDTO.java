package backend.karinitos.dto.presentaciones;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PresentacionPrecioDTO(

    @NotNull(message = "es obligatorio")
    @Positive(message = "debe ser positivo")
    @Digits(
        integer = 10,
        fraction = 2,
        message = "máximo 10 enteros y 2 decimales"
    )
    BigDecimal precioOriginal

) {}
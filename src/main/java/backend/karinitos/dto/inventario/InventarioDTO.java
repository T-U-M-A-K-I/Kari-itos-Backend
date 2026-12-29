package backend.karinitos.dto.inventario;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record InventarioDTO(

        Long idPresentacion,
        Long idProducto,
        String producto,
        String presentacion,
        String codigo,
        int stockMinimo,
        boolean activo,
        long fisico,
        long reservado,
        long disponible,
        String estado

) {

    // ENTRADAS, SALIDAS Y AJUSTES

    public record Operacion(

            @NotNull(message = "Falta la presentación")
            @Positive(message = "ID inválido")
            Long idPresentacion,

            @NotNull(message = "Falta la cantidad")
            @Positive(message = "Debe ser positiva")
            @Digits(integer = 10, fraction = 0, message = "Usa unidades enteras")
            @Max(value = 2147483647, message = "Cantidad fuera de rango")
            BigDecimal cantidad,

            @Size(max = 500, message = "Máximo 500 caracteres")
            String observacion,

            String tipo,

            UUID idOperacion

    ) {}

    // REGISTRO DE RESERVAS

    public record Solicitud(

            @NotNull(message = "Falta la presentación")
            @Positive(message = "ID inválido")
            Long idPresentacion,

            @NotNull(message = "Falta la cantidad")
            @Positive(message = "Debe ser positiva")
            @Digits(integer = 10, fraction = 0, message = "Usa unidades enteras")
            @Max(value = 2147483647, message = "Cantidad fuera de rango")
            BigDecimal cantidad,

            @Size(max = 120, message = "Máximo 120 caracteres")
            String nombreCliente,

            @Size(max = 20, message = "Máximo 20 caracteres")
            String telefonoCliente,

            OffsetDateTime fechaVencimiento,

            @Size(max = 500, message = "Máximo 500 caracteres")
            String observacion,

            UUID idOperacion

    ) {}

    // RESPUESTA DE MOVIMIENTOS

    public record Movimiento(

            Long idMovimiento,
            Long idPresentacion,
            Long idUsuario,
            String tipo,
            int cantidad,
            OffsetDateTime fechaMovimiento,
            String observacion,
            Long idReserva,
            boolean automatico,
            UUID idOperacion

    ) {}

    // RESPUESTA DE RESERVAS

    public record Reserva(

            Long idReserva,
            Long idPresentacion,
            Long idUsuario,
            String nombreCliente,
            String telefonoCliente,
            int cantidad,
            OffsetDateTime fechaReserva,
            OffsetDateTime fechaVencimiento,
            OffsetDateTime fechaFinalizacion,
            String estado,
            String observacion

    ) {}

    // RESPUESTA DE UNA OPERACIÓN

    public record Resultado(

            Movimiento movimiento,
            InventarioDTO saldo

    ) {}
}
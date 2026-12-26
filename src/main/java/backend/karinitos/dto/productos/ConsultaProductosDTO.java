package backend.karinitos.dto.productos;

import jakarta.validation.constraints.*;
import org.springframework.data.domain.PageRequest;

public record ConsultaProductosDTO(

    @Size(max = 150, message = "máximo 150 caracteres")
    String buscar,

    @Min(value = 0, message = "mínimo 0")
    @Max(value = 1000000, message = "máximo 1000000")
    Integer pagina,

    @Min(value = 1, message = "mínimo 1")
    @Max(value = 100, message = "máximo 100")
    Integer tamano

) {

    public ConsultaProductosDTO {
        buscar = buscar == null ? "" : buscar.strip();
        pagina = pagina == null ? 0 : pagina;
        tamano = tamano == null ? 20 : tamano;
    }

    public PageRequest solicitud() {
        return PageRequest.of(pagina, tamano);
    }
}
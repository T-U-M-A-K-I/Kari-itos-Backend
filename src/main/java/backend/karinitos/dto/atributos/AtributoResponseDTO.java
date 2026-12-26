package backend.karinitos.dto.atributos;

import java.util.List;

public record AtributoResponseDTO(

    Long idAtributo,
    String nombre,
    boolean activo,
    List<ValorResponseDTO> valores

) {}
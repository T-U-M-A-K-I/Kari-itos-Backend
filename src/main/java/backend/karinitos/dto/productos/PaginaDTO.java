package backend.karinitos.dto.productos;

import java.util.List;

import org.springframework.data.domain.Page;

public record PaginaDTO<T>(

    List<T> contenido,
    int pagina,
    int tamano,
    long totalElementos,
    int totalPaginas

) {

    public static <T> PaginaDTO<T> de(Page<T> p) {
        return new PaginaDTO<>(
                p.getContent(),
                p.getNumber(),
                p.getSize(),
                p.getTotalElements(),
                p.getTotalPages()
        );
    }
}
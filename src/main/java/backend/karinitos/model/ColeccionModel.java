package backend.karinitos.model;

import backend.karinitos.dto.colecciones.ColeccionDTO;

public record ColeccionModel(
        Long idColeccion,
        String nombre,
        String slug,
        String descripcion,
        String imagenUrl,
        String imagenPublicId,
        int orden,
        boolean destacada,
        boolean activo
) {

    public ColeccionDTO dto() {
        return new ColeccionDTO(
                idColeccion,
                nombre,
                slug,
                descripcion,
                imagenUrl,
                orden,
                destacada,
                activo
        );
    }
}
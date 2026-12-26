package backend.karinitos.service;

import backend.karinitos.dto.categorias.CategoriaResponseDTO;
import backend.karinitos.exception.RecursoNoEncontradoException;
import backend.karinitos.model.CategoriasModel;
import backend.karinitos.repository.CategoriasRepository;
import backend.karinitos.service.ImagenesService.ImagenSubida;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoriaImagenService {

    private final CategoriasRepository repo;
    private final ImagenesService imagenes;
    private final EntityManager em;
    private final TransactionTemplate tx;

    private record Cambio(
            CategoriaResponseDTO categoria,
            String anterior
    ) {}

    // ==========================================
    // SUBIR O REEMPLAZAR IMAGEN
    // ==========================================

    public CategoriaResponseDTO subir(Long id, MultipartFile archivo) {

        if (!repo.existsById(id)) {
            throw new RecursoNoEncontradoException("Categoría no encontrada");
        }

        ImagenSubida nueva = imagenes.subir(
                archivo,
                "karinitos/categorias/" + id
        );

        return cambiar(id, nueva);
    }

    // ==========================================
    // ELIMINAR IMAGEN
    // ==========================================

    public void eliminar(Long id) {

        cambiar(id, null);
    }

    // ==========================================
    // ACTUALIZAR REFERENCIAS EN POSTGRESQL
    // ==========================================

    private CategoriaResponseDTO cambiar(Long id, ImagenSubida nueva) {

        Cambio cambio;

        try {

            cambio = tx.execute(status -> {

                CategoriasModel categoria = em.find(
                        CategoriasModel.class,
                        id,
                        LockModeType.PESSIMISTIC_WRITE
                );

                if (categoria == null) {
                    throw new RecursoNoEncontradoException(
                            "Categoría no encontrada"
                    );
                }

                String anterior = categoria.getImagenPublicId();

                categoria.setImagenPublicId(
                        nueva == null ? null : nueva.publicId()
                );

                categoria.setImagenUrl(
                        nueva == null ? null : nueva.url()
                );

                CategoriaResponseDTO dto = new CategoriaResponseDTO(
                        categoria.getIdCategoria(),
                        categoria.getNombre(),
                        categoria.getSlug(),
                        categoria.getDescripcion(),
                        categoria.getImagenUrl(),
                        categoria.getOrden(),
                        categoria.getActivo()
                );

                return new Cambio(dto, anterior);
            });

        } catch (RuntimeException ex) {

            if (nueva != null) {
                limpiarSiNoSeGuardo(id, nueva.publicId());
            }

            throw ex;
        }

        imagenes.intentarEliminar(cambio.anterior());

        return cambio.categoria();
    }

    // ==========================================
    // LIMPIAR IMAGEN ANTE ERROR DE BASE DE DATOS
    // ==========================================

    private void limpiarSiNoSeGuardo(Long id, String publicId) {

        try {

            boolean sinReferencia = repo.findById(id)
                    .map(CategoriasModel::getImagenPublicId)
                    .filter(publicId::equals)
                    .isEmpty();

            if (sinReferencia) {
                imagenes.intentarEliminar(publicId);
            }

        } catch (RuntimeException ex) {

            log.warn("Verificar la categoría {} antes de borrar {}",
                    id, publicId);
        }
    }
}
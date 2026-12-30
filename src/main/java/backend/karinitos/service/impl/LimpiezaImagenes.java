package backend.karinitos.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class LimpiezaImagenes {

    private final JdbcTemplate db;
    private final Cloudinary cloudinary;

    // Registrar una reserva antes de subir la imagen
    void reservar(String id) {

        db.update("""
                insert into borrados_imagen_producto(public_id, proximo)
                values (?, now() + interval '1 hour')
                """, id);
    }

    // Confirmar que la imagen se guardó correctamente
    void confirmar(String id) {

        int filas = db.update("""
                delete from borrados_imagen_producto
                where public_id = ?
                and intentos = 0
                """, id);

        if (filas != 1) {
            throw new IllegalStateException(
                    "La reserva de imagen ha vencido");
        }
    }

    // Registrar una imagen que debe eliminarse
    void retirar(Long producto, String id) {

        if (id != null && id.startsWith("karinitos/productos/" + producto + "/")) {

            db.update("""
                    insert into borrados_imagen_producto(public_id)
                    values (?)
                    on conflict do nothing
                    """, id);
        }
    }

    // Adelantar limpieza si falla una subida
    void adelantar(List<String> reservas) {

        try {

            for (String id : reservas) {

                db.update("""
                        update borrados_imagen_producto
                        set proximo = now() + interval '1 minute'
                        where public_id = ?
                        """, id);
            }

        } catch (RuntimeException ex) {

            log.warn("Se mantiene el plazo original de limpieza");
        }
    }

    // Procesar eliminaciones pendientes
    // Proteger imágenes utilizadas por productos y colecciones

    @Scheduled(fixedDelayString = "${app.imagenes.reintento-ms:30000}", initialDelay = 30000)
    public void procesar() {

        var ids = db.queryForList("""
                update borrados_imagen_producto
                set proximo = now() + interval '10 minutes',
                    intentos = intentos + 1

                where public_id in (

                    select b.public_id
                    from borrados_imagen_producto b

                    where b.proximo <= now()

                    and not exists (
                        select 1
                        from imagenes_producto i
                        where i.imagen_public_id = b.public_id
                    )

                    and not exists (
                        select 1
                        from colecciones c
                        where c.imagen_public_id = b.public_id
                    )

                    order by b.proximo
                    limit 10
                    for update skip locked
                )

                returning public_id
                """, String.class);

        for (String id : ids) {

            try {

                var respuesta = cloudinary.uploader().destroy(
                        id,
                        ObjectUtils.asMap(
                                "resource_type", "image",
                                "invalidate", true));

                Object resultado = respuesta.get("result");

                if ("ok".equals(resultado) || "not found".equals(resultado)) {

                    db.update("""
                            delete from borrados_imagen_producto
                            where public_id = ?
                            """, id);

                    continue;
                }

            } catch (Exception ex) {

                log.warn(
                        "Fallo de limpieza ({})",
                        ex.getClass().getSimpleName());
            }

            log.warn("Se reintentará la eliminación de {}", id);
        }
    }
}
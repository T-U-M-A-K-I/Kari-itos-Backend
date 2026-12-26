package backend.karinitos.service.impl;

import backend.karinitos.service.ImagenesService;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.springframework.http.HttpStatus.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryImagenesService implements ImagenesService {

    private final Cloudinary cloudinary;

    private static final Set<String> FORMATOS = Set.of("jpg", "jpeg", "png", "webp");

    // ==========================================
    // SUBIR IMAGEN
    // ==========================================

    @Override
    public ImagenSubida subir(MultipartFile archivo, String carpeta) {

        return subir(archivo, carpeta, id -> {
        });
    }

    ImagenSubida subir(
            MultipartFile archivo,
            String carpeta,
            java.util.function.Consumer<String> reservar) {

        byte[] bytes = validar(archivo);

        String id = carpeta + "/" + UUID.randomUUID();

        reservar.accept(id);

        Map<?, ?> respuesta;

        try {

            respuesta = cloudinary.uploader().upload(
                    bytes,
                    ObjectUtils.asMap(
                            "resource_type", "image",
                            "asset_folder", carpeta,
                            "public_id", id,
                            "allowed_formats", FORMATOS.toArray(String[]::new),
                            "overwrite", false,
                            "return_error", true));

        } catch (IOException | RuntimeException ex) {

            Throwable causa = org.springframework.core.NestedExceptionUtils
                    .getMostSpecificCause(ex);

            log.error("CLD falloJava={} causa={}",
                    ex.getClass().getSimpleName(),
                    causa.getClass().getSimpleName());

            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "No se pudo completar la subida");
        }

        // VERIFICAR ERROR DEVUELTO POR CLOUDINARY

        if (respuesta.get("error") instanceof Map<?, ?> error) {

            String texto = String.valueOf(error.get("message"))
                    .toLowerCase(Locale.ROOT);

            String motivo = java.util.stream.Stream.of(
                    "invalid signature",
                    "stale request",
                    "timestamp",
                    "api key",
                    "api_key",
                    "cloud name",
                    "cloud_name",
                    "not allowed",
                    "permission",
                    "asset_folder",
                    "folder",
                    "public_id",
                    "allowed_formats",
                    "invalid image",
                    "format",
                    "too large",
                    "quota",
                    "invalid json").filter(texto::contains).findFirst().orElse("otro");

            log.error("CLD subida={} motivo={} pingJava={}",
                    error.get("http_code"),
                    motivo,
                    pingJava());

            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "Error en la respuesta de Cloudinary");
        }

        // VERIFICAR RESPUESTA EXITOSA

        boolean mismoId = id.equals(respuesta.get("public_id"));

        boolean existente = Boolean.TRUE.equals(respuesta.get("existing"));

        String url = respuesta.get("secure_url") instanceof String s ? s : "";

        if (!mismoId || existente || !url.startsWith("https://")) {

            log.error("CLD idCoincide={} existente={} urlSegura={}",
                    mismoId,
                    existente,
                    url.startsWith("https://"));

            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "Respuesta de imagen inesperada");
        }

        return new ImagenSubida(id, url);
    }

    private String pingJava() {

        try {

            var resultado = cloudinary.api().ping(ObjectUtils.emptyMap());

            return "ok".equals(resultado.get("status"))
                    ? "OK"
                    : "INESPERADO";

        } catch (com.cloudinary.api.AuthorizationRequired ex) {

            return "401";

        } catch (com.cloudinary.api.exceptions.NotAllowed ex) {

            return "403";

        } catch (Exception ex) {

            return ex.getClass().getSimpleName();
        }
    }

    // ==========================================
    // VALIDAR IMAGEN
    // ==========================================

    private byte[] validar(MultipartFile archivo) {

        if (archivo.isEmpty()) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "El archivo está vacío");
        }

        if (archivo.getSize() > 5L * 1024 * 1024) {
            throw new ResponseStatusException(
                    CONTENT_TOO_LARGE,
                    "Máximo 5 MB por imagen");
        }

        try {

            byte[] bytes = archivo.getBytes();

            try (var entrada = new MemoryCacheImageInputStream(
                    new ByteArrayInputStream(bytes))) {

                var lectores = ImageIO.getImageReaders(entrada);

                if (!lectores.hasNext()) {
                    throw formatoInvalido();
                }

                var lector = lectores.next();

                try {

                    lector.setInput(entrada);

                    String formato = lector.getFormatName()
                            .toLowerCase(Locale.ROOT);

                    if (!FORMATOS.contains(formato)) {
                        throw formatoInvalido();
                    }

                    long pixeles = (long) lector.getWidth(0)
                            * lector.getHeight(0);

                    if (pixeles <= 0 || pixeles > 20_000_000) {
                        throw new ResponseStatusException(
                                BAD_REQUEST,
                                "Dimensiones inválidas o superiores a 20 megapíxeles");
                    }

                    lector.read(0);

                    return bytes;

                } finally {
                    lector.dispose();
                }
            }

        } catch (ResponseStatusException ex) {

            throw ex;

        } catch (IOException | RuntimeException ex) {

            throw formatoInvalido();
        }
    }

    // ==========================================
    // FORMATO INVALIDO
    // ==========================================

    private ResponseStatusException formatoInvalido() {

        return new ResponseStatusException(
                UNSUPPORTED_MEDIA_TYPE,
                "Selecciona una imagen JPG, PNG o WebP válida");
    }

    // ==========================================
    // ELIMINAR IMAGEN
    // ==========================================

    @Override
    public void intentarEliminar(String publicId) {

        if (publicId == null || publicId.isBlank()) {
            return;
        }

        try {

            Map<?, ?> resultado = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap(
                            "resource_type", "image",
                            "invalidate", true));

            if ("ok".equals(resultado.get("result"))
                    || "not found".equals(resultado.get("result"))) {

                return;
            }

        } catch (IOException | RuntimeException ex) {

            log.warn("Falló el borrado remoto ({})",
                    ex.getClass().getSimpleName());
        }

        log.warn("Revisar en Cloudinary. Eliminación pendiente de {}", publicId);
    }
}

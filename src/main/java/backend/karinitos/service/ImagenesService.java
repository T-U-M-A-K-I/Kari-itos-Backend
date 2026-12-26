package backend.karinitos.service;

import org.springframework.web.multipart.MultipartFile;

public interface ImagenesService {

    record ImagenSubida(
            String publicId,
            String url
    ) {}

    ImagenSubida subir(MultipartFile archivo, String carpeta);

    void intentarEliminar(String publicId);
}
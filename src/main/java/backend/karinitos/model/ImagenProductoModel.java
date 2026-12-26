package backend.karinitos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "imagenes_producto")
public class ImagenProductoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_imagen")
    private Long idImagen;

    @Column(name = "id_producto", nullable = false, updatable = false)
    private Long idProducto;

    @Column(name = "id_valor")
    private Long idValor;

    @Column(name = "url_imagen", nullable = false, columnDefinition = "text")
    private String urlImagen;

    @Column(name = "imagen_public_id", length = 255)
    private String imagenPublicId;

    @Column(name = "texto_alternativo", length = 180)
    private String textoAlternativo;

    @Column(nullable = false)
    private int orden;
}

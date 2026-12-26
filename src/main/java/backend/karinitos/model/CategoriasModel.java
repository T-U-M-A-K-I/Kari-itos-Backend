package backend.karinitos.model;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Table(
    name = "categorias",
    check = @CheckConstraint(
        name = "ck_categorias_orden",
        constraint = "orden >= 0"
    )
)
@Getter
@Setter
@NoArgsConstructor
@DynamicUpdate
public class CategoriasModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Long idCategoria;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120, updatable = false)
    private String slug;

    @Column(columnDefinition = "text")
    private String descripcion;

    @Column(name = "imagen_url", columnDefinition = "text")
    private String imagenUrl;

    @Column(name = "imagen_public_id", length = 255)
    private String imagenPublicId;

    @ColumnDefault("0")
    @Column(nullable = false)
    private Integer orden = 0;

    @ColumnDefault("true")
    @Column(nullable = false)
    private Boolean activo = true;
}
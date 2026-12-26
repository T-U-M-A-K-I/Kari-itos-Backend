package backend.karinitos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Getter
@Setter
@Entity
@DynamicUpdate
@Table(
    name = "productos",
    indexes = @Index(
        name = "ix_productos_categoria",
        columnList = "id_categoria"
    )
)
public class ProductosModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long idProducto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private CategoriasModel categoria;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, unique = true, updatable = false, length = 180)
    private String slug;

    @Column(columnDefinition = "text")
    private String descripcion;

    @ColumnDefault("false")
    @Column(nullable = false)
    private boolean destacado;

    @ColumnDefault("true")
    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "meta_titulo", length = 160)
    private String metaTitulo;

    @Column(name = "meta_descripcion", length = 320)
    private String metaDescripcion;

    @ColumnDefault("now()")
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private OffsetDateTime fechaRegistro;

    @ColumnDefault("now()")
    @Column(name = "fecha_actualizacion", nullable = false)
    private OffsetDateTime fechaActualizacion;

    @PrePersist
    void registrarFechas() {
        fechaRegistro = OffsetDateTime.now(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.MICROS);

        fechaActualizacion = fechaRegistro;
    }

    @PreUpdate
    void actualizarFecha() {
        fechaActualizacion = OffsetDateTime.now(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.MICROS);
    }
}
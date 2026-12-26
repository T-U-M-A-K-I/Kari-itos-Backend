package backend.karinitos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(
    name = "presentaciones_producto",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"id_producto", "nombre"}
    ),
    check = @CheckConstraint(
        constraint = "precio_original > 0 AND stock_minimo >= 0"
    )
)
public class PresentacionesProductoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_presentacion")
    private Long idPresentacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private ProductosModel producto;

    @Column(nullable = false, unique = true, length = 60)
    private String codigo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(
        name = "precio_original",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal precioOriginal;

    @ColumnDefault("0")
    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo;

    @Column(name = "codigo_barras", unique = true, length = 64)
    private String codigoBarras;

    @ColumnDefault("true")
    @Column(nullable = false)
    private boolean activo = true;

    @ManyToMany
    @JoinTable(
        name = "presentaciones_valores",
        joinColumns = @JoinColumn(name = "id_presentacion"),
        inverseJoinColumns = @JoinColumn(name = "id_valor")
    )
    private Set<ValoresAtributoModel> valores = new LinkedHashSet<>();
}
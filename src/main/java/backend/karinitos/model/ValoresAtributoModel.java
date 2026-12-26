package backend.karinitos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(
    name = "valores_atributo",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"id_atributo", "valor"}
    )
)
public class ValoresAtributoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_valor")
    private Long idValor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_atributo",
        nullable = false,
        updatable = false
    )
    private AtributosModel atributo;

    @Column(nullable = false, length = 120)
    private String valor;

    @ColumnDefault("true")
    @Column(nullable = false)
    private boolean activo = true;
}
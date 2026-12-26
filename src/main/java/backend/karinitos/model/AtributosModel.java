package backend.karinitos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "atributos")
public class AtributosModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_atributo")
    private Long idAtributo;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    @ColumnDefault("true")
    @Column(nullable = false)
    private boolean activo = true;

    @OneToMany(mappedBy = "atributo")
    @OrderBy("idValor ASC")
    private List<ValoresAtributoModel> valores = new ArrayList<>();
}
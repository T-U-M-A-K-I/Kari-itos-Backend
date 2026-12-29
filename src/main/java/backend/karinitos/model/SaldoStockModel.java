package backend.karinitos.model;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

@Entity
@Getter
@Immutable
@Subselect("select id_presentacion, disponible from public.v_inventario")
public class SaldoStockModel {

    @Id
    @Column(name = "id_presentacion")
    private Long idPresentacion;

    private long disponible;
}

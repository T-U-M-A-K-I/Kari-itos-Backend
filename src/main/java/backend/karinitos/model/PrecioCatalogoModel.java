package backend.karinitos.model;

import jakarta.persistence.*;
import lombok.Getter;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Immutable
@Getter
@Subselect("select * from public.v_precios_catalogo")
public class PrecioCatalogoModel {

    @Id
    @Column(name = "id_presentacion")
    private Long idPresentacion;

    @Column(name = "id_producto")
    private Long idProducto;

    private long disponible;

    @Column(name = "precio_original")
    private BigDecimal precioOriginal;

    @Column(name = "precio_final")
    private BigDecimal precioFinal;

    @Column(name = "tipo_descuento")
    private String tipoDescuento;

    @Column(name = "valor_descuento")
    private BigDecimal valorDescuento;

    @Column(name = "fin_oferta")
    private OffsetDateTime finOferta;
}
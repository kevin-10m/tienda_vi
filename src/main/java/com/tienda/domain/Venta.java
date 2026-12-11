package com.tienda.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "venta")
public class Venta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venta")
    private Integer idVenta;

    @ManyToOne
    @JoinColumn(name = "id_factura", nullable = false)
    private Factura factura;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    //Precio del producto en el momento de la compra
    @Column(name = "precio_historico", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioHistorico;

    @Column(nullable = false)
    private Integer cantidad;

    public BigDecimal getTotal() {
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }
}

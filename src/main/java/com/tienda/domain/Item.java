package com.tienda.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

//Un producto dentro del carrito de compras (no es una entidad, vive en la sesión)
@Getter
@Setter
public class Item implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer idProducto;
    private String descripcion;
    private BigDecimal precio;
    private String rutaImagen;
    private int existencias;
    private int cantidad;

    public Item(Producto producto, int cantidad) {
        this.idProducto = producto.getIdProducto();
        this.descripcion = producto.getDescripcion();
        this.precio = producto.getPrecio();
        this.rutaImagen = producto.getRutaImagen();
        this.existencias = producto.getExistencias();
        this.cantidad = cantidad;
    }

    public BigDecimal getTotal() {
        return precio.multiply(BigDecimal.valueOf(cantidad));
    }
}

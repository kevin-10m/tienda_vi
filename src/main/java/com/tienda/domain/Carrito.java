package com.tienda.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//Carrito de compras guardado en la sesión del usuario
public class Carrito implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<Integer, Item> items = new LinkedHashMap<>();

    public List<Item> getItems() {
        return new ArrayList<>(items.values());
    }

    public Item getItem(Integer idProducto) {
        return items.get(idProducto);
    }

    public void agregar(Item item) {
        items.put(item.getIdProducto(), item);
    }

    public void eliminar(Integer idProducto) {
        items.remove(idProducto);
    }

    public void vaciar() {
        items.clear();
    }

    public boolean isVacio() {
        return items.isEmpty();
    }

    //Cantidad total de unidades (para el contador del menú)
    public int getCantidadTotal() {
        return items.values().stream().mapToInt(Item::getCantidad).sum();
    }

    public BigDecimal getTotal() {
        return items.values().stream()
                .map(Item::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

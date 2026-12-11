package com.tienda.service;

import com.tienda.domain.Carrito;
import com.tienda.domain.Item;
import com.tienda.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//Maneja el carrito guardado en la sesión ("carrito"), así las plantillas pueden leerlo con ${session.carrito}
@Service
@RequiredArgsConstructor
public class CarritoService {

    private static final String ATRIBUTO = "carrito";

    private final HttpSession session;
    private final ProductoRepository productoRepository;

    public Carrito getCarrito() {
        Carrito carrito = (Carrito) session.getAttribute(ATRIBUTO);
        if (carrito == null) {
            carrito = new Carrito();
            session.setAttribute(ATRIBUTO, carrito);
        }
        return carrito;
    }

    //Agrega un producto o suma la cantidad si ya estaba; nunca supera las existencias
    @Transactional(readOnly = true)
    public void agregar(Integer idProducto, int cantidad) {
        var producto = productoRepository.findById(idProducto)
                .filter(p -> p.isActivo() && p.getExistencias() > 0)
                .orElseThrow(() -> new IllegalArgumentException("Producto no disponible: " + idProducto));
        Carrito carrito = getCarrito();
        Item item = carrito.getItem(idProducto);
        int nuevaCantidad = (item == null ? 0 : item.getCantidad()) + Math.max(cantidad, 1);
        item = new Item(producto, Math.min(nuevaCantidad, producto.getExistencias()));
        carrito.agregar(item);
        session.setAttribute(ATRIBUTO, carrito);
    }

    //Cambia la cantidad de un producto; si es 0 o menos se elimina del carrito
    public void actualizar(Integer idProducto, int cantidad) {
        Carrito carrito = getCarrito();
        Item item = carrito.getItem(idProducto);
        if (item == null) {
            return;
        }
        if (cantidad <= 0) {
            carrito.eliminar(idProducto);
        } else {
            item.setCantidad(Math.min(cantidad, item.getExistencias()));
        }
        session.setAttribute(ATRIBUTO, carrito);
    }

    public void eliminar(Integer idProducto) {
        Carrito carrito = getCarrito();
        carrito.eliminar(idProducto);
        session.setAttribute(ATRIBUTO, carrito);
    }

    public void vaciar() {
        Carrito carrito = getCarrito();
        carrito.vaciar();
        session.setAttribute(ATRIBUTO, carrito);
    }
}

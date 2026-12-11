package com.tienda.service;

import com.tienda.domain.Carrito;
import com.tienda.domain.Factura;
import com.tienda.domain.Item;
import com.tienda.domain.Venta;
import com.tienda.repository.FacturaRepository;
import com.tienda.repository.ProductoRepository;
import com.tienda.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    /*
     * Crea la factura con una venta por producto y rebaja las existencias.
     * Todo ocurre en una sola transacción: si algo falla no se guarda nada.
     */
    @Transactional
    public Factura facturar(String username, Carrito carrito) {
        if (carrito.isVacio()) {
            throw new IllegalStateException("El carrito está vacío");
        }
        var usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + username));

        Factura factura = new Factura();
        factura.setUsuario(usuario);
        factura.setFecha(LocalDateTime.now());
        factura.setEstado(Factura.Estado.Pagada);

        BigDecimal total = BigDecimal.ZERO;
        for (Item item : carrito.getItems()) {
            var producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new IllegalStateException("Producto no existe: " + item.getIdProducto()));
            if (producto.getExistencias() < item.getCantidad()) {
                throw new IllegalStateException("No hay existencias suficientes de " + producto.getDescripcion());
            }
            producto.setExistencias(producto.getExistencias() - item.getCantidad());
            productoRepository.save(producto);

            Venta venta = new Venta();
            venta.setFactura(factura);
            venta.setProducto(producto);
            venta.setPrecioHistorico(producto.getPrecio());
            venta.setCantidad(item.getCantidad());
            factura.getVentas().add(venta);
            total = total.add(venta.getTotal());
        }
        factura.setTotal(total);
        return facturaRepository.save(factura);
    }

    @Transactional(readOnly = true)
    public Optional<Factura> getFactura(Integer idFactura) {
        //Se recorre el detalle dentro de la transacción para cargarlo
        var factura = facturaRepository.findById(idFactura);
        factura.ifPresent(f -> f.getVentas().size());
        return factura;
    }
}

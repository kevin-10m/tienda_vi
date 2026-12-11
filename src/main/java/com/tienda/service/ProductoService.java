package com.tienda.service;

import com.tienda.domain.Producto;
import com.tienda.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j

@Service
@RequiredArgsConstructor
public class ProductoService {

    //Se enlaza con el repositorio por medio de un ProductoRepository
    private final ProductoRepository productoRepository;
    private final FirebaseStorageService FirebaseStorageService;

    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean activo) {
        if (activo) {    //Si solo quiero las productos activas
            return productoRepository.findByActivoTrue();
        } else {   //Quiero todas las productos 
            return productoRepository.findAll();
        }
    }

    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto);
    }

    //Productos activos de una categoría (para la tienda pública)
    @Transactional(readOnly = true)
    public List<Producto> getProductosPorCategoria(Integer idCategoria) {
        return productoRepository.findByActivoTrueAndCategoriaIdCategoria(idCategoria);
    }

    //Consulta derivada por rango de precios
    @Transactional(readOnly = true)
    public List<Producto> consultaDerivada(BigDecimal precioInf, BigDecimal precioSup) {
        return productoRepository.findByPrecioBetweenOrderByPrecioAsc(precioInf, precioSup);
    }

    //Consulta JPQL por rango de precios
    @Transactional(readOnly = true)
    public List<Producto> consultaJPQL(BigDecimal precioInf, BigDecimal precioSup) {
        return productoRepository.consultaJPQL(precioInf, precioSup);
    }

    //Consulta SQL nativa por rango de precios
    @Transactional(readOnly = true)
    public List<Producto> consultaSQL(BigDecimal precioInf, BigDecimal precioSup) {
        return productoRepository.consultaSQL(precioInf, precioSup);
    }

    //Si el Producto tiene un valor... se hace un update... si no tiene valor un insert
    public void save(Producto producto, MultipartFile imagenFile) {
        producto = productoRepository.save(producto);
        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String rutaImagen = FirebaseStorageService.uploadImage(
                        imagenFile,
                        "producto",
                        producto.getIdProducto());
                producto.setRutaImagen(rutaImagen);
                productoRepository.save(producto);
            } catch (Exception e) {
                log.warn("No fue posible subir la imagen producto: " + producto.getIdProducto(), e);
            }
        }
    }

//Se valida si la producto existe y luego se intenta eliminar
    public void delete(Integer idProducto) {
        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException("La producto no existe: " + idProducto);
        }
        try {
            productoRepository.deleteById(idProducto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se elimina la producto, tiene dados asociados: " + idProducto, e);
        }
    }
}

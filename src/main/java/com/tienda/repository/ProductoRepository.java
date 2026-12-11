package com.tienda.repository;

import com.tienda.domain.Producto;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository
        extends JpaRepository<Producto,Integer> {

    //Se crea una consulta "derivada" para recuperar SOLO los registros de las productos activas
    public List<Producto> findByActivoTrue();

    //Consulta derivada: productos activos de una categoría específica
    public List<Producto> findByActivoTrueAndCategoriaIdCategoria(Integer idCategoria);

    //Consulta derivada: productos con precio dentro de un rango, ordenados por precio
    public List<Producto> findByPrecioBetweenOrderByPrecioAsc(BigDecimal precioInf, BigDecimal precioSup);

    //Consulta JPQL: misma consulta pero escrita sobre las entidades
    @Query(value = "SELECT p FROM Producto p WHERE p.precio BETWEEN :precioInf AND :precioSup ORDER BY p.precio ASC")
    public List<Producto> consultaJPQL(@Param("precioInf") BigDecimal precioInf, @Param("precioSup") BigDecimal precioSup);

    //Consulta SQL nativa: misma consulta escrita directamente sobre las tablas de MySQL
    @Query(nativeQuery = true,
            value = "SELECT * FROM producto p WHERE p.precio BETWEEN :precioInf AND :precioSup ORDER BY p.precio ASC")
    public List<Producto> consultaSQL(@Param("precioInf") BigDecimal precioInf, @Param("precioSup") BigDecimal precioSup);
}

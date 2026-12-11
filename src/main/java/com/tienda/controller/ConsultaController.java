package com.tienda.controller;

import com.tienda.domain.Producto;
import com.tienda.service.ProductoService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/consultas")
public class ConsultaController {

    private final ProductoService productoService;
    private final MessageSource messageSource;

    //Muestra la página de consultas con todos los productos
    @GetMapping("/listado")
    public String listado(Model model) {
        var productos = productoService.getProductos(false);
        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("tipoConsulta", "todas");
        return "consultas/listado";
    }

    @PostMapping("/consultaDerivada")
    public String consultaDerivada(@RequestParam BigDecimal precioInf,
            @RequestParam BigDecimal precioSup, Model model) {
        return consultar("derivada", precioInf, precioSup, productoService::consultaDerivada, model);
    }

    @PostMapping("/consultaJPQL")
    public String consultaJPQL(@RequestParam BigDecimal precioInf,
            @RequestParam BigDecimal precioSup, Model model) {
        return consultar("jpql", precioInf, precioSup, productoService::consultaJPQL, model);
    }

    @PostMapping("/consultaSQL")
    public String consultaSQL(@RequestParam BigDecimal precioInf,
            @RequestParam BigDecimal precioSup, Model model) {
        return consultar("sql", precioInf, precioSup, productoService::consultaSQL, model);
    }

    //Lógica común: valida el rango, ejecuta la consulta y carga el modelo
    private String consultar(String tipo, BigDecimal precioInf, BigDecimal precioSup,
            BiFunction<BigDecimal, BigDecimal, List<Producto>> consulta, Model model) {
        List<Producto> productos;
        if (precioInf.compareTo(precioSup) > 0) {
            model.addAttribute("error", messageSource.getMessage("consulta.error", null, Locale.getDefault()));
            productos = List.of();
        } else {
            productos = consulta.apply(precioInf, precioSup);
        }
        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);
        model.addAttribute("tipoConsulta", tipo);
        return "consultas/listado";
    }
}

package com.tienda.controller;

import com.tienda.service.CategoriaService;
import com.tienda.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    //Página principal de la tienda: muestra todos los productos activos
    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("productos", productoService.getProductos(true));
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        model.addAttribute("categoriaActual", 0);
        return "index";
    }

    //Muestra solo los productos activos de la categoría seleccionada
    @GetMapping("/productos/categoria/{idCategoria}")
    public String porCategoria(@PathVariable Integer idCategoria, Model model) {
        model.addAttribute("productos", productoService.getProductosPorCategoria(idCategoria));
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        model.addAttribute("categoriaActual", idCategoria);
        return "index";
    }
}

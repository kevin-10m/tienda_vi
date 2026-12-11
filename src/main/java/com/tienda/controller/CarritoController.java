package com.tienda.controller;

import com.tienda.service.CarritoService;
import com.tienda.service.FacturaService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;
    private final FacturaService facturaService;
    private final MessageSource messageSource;

    @GetMapping("/carrito/listado")
    public String listado(Model model) {
        model.addAttribute("carrito", carritoService.getCarrito());
        return "carrito/listado";
    }

    //Agrega un producto y regresa a la página desde donde se agregó
    @PostMapping("/carrito/agregar")
    public String agregar(@RequestParam Integer idProducto,
            @RequestParam(defaultValue = "1") int cantidad,
            HttpServletRequest request, RedirectAttributes redirect) {
        try {
            carritoService.agregar(idProducto, cantidad);
            redirect.addFlashAttribute("todoOk", mensaje("carrito.agregado"));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", mensaje("carrito.error.actualizar"));
        }
        return "redirect:" + rutaOrigen(request);
    }

    //Toma solo la ruta local del Referer para no redirigir a otros sitios
    private String rutaOrigen(HttpServletRequest request) {
        try {
            var uri = java.net.URI.create(request.getHeader("Referer"));
            String ruta = uri.getRawPath();
            if (ruta == null || ruta.isBlank() || !ruta.startsWith("/") || ruta.startsWith("//")) {
                return "/";
            }
            return uri.getRawQuery() == null ? ruta : ruta + "?" + uri.getRawQuery();
        } catch (Exception e) {
            return "/";
        }
    }

    @PostMapping("/carrito/actualizar")
    public String actualizar(@RequestParam Integer idProducto, @RequestParam int cantidad) {
        carritoService.actualizar(idProducto, cantidad);
        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/eliminar/{idProducto}")
    public String eliminar(@PathVariable Integer idProducto, RedirectAttributes redirect) {
        carritoService.eliminar(idProducto);
        redirect.addFlashAttribute("todoOk", mensaje("carrito.eliminado"));
        return "redirect:/carrito/listado";
    }

    //Esta ruta exige autenticación: si el usuario no ha ingresado, Spring lo manda al login y luego regresa aquí
    @GetMapping("/carrito/ingresar")
    public String ingresar() {
        return "redirect:/carrito/listado";
    }

    @PostMapping("/facturar/carrito")
    public String facturar(Principal principal, RedirectAttributes redirect) {
        try {
            var factura = facturaService.facturar(principal.getName(), carritoService.getCarrito());
            carritoService.vaciar();
            redirect.addFlashAttribute("todoOk",
                    String.format(mensaje("carrito.facturacion.ok"), factura.getIdFactura()));
            return "redirect:/facturar/ver/" + factura.getIdFactura();
        } catch (Exception e) {
            log.warn("Error al facturar", e);
            redirect.addFlashAttribute("error", mensaje("carrito.error.facturar") + " " + e.getMessage());
            return "redirect:/carrito/listado";
        }
    }

    //Muestra una factura; solo su dueño o un administrador pueden verla
    @GetMapping("/facturar/ver/{idFactura}")
    public String verFactura(@PathVariable Integer idFactura, Principal principal,
            HttpServletRequest request, Model model) {
        var factura = facturaService.getFactura(idFactura)
                .orElseThrow(() -> new AccessDeniedException("Factura no existe"));
        boolean esDueno = factura.getUsuario().getUsername().equals(principal.getName());
        if (!esDueno && !request.isUserInRole("ADMIN")) {
            throw new AccessDeniedException("La factura no pertenece al usuario");
        }
        model.addAttribute("factura", factura);
        return "carrito/factura";
    }

    private String mensaje(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }
}

package com.tienda.controller;

import com.tienda.domain.Ruta;
import com.tienda.service.RolService;
import com.tienda.service.RutaService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/ruta")
public class RutaController {

    private final RutaService rutaService;
    private final RolService rolService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var rutas = rutaService.getRutas();
        model.addAttribute("rutasProtegidas", rutas.stream().filter(Ruta::isRequiereRol).toList());
        model.addAttribute("rutasAbiertas", rutas.stream().filter(r -> !r.isRequiereRol()).toList());
        model.addAttribute("totalRutas", rutas.size());
        model.addAttribute("roles", rolService.getRoles());
        return "ruta/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("rutaForm") @Valid Ruta ruta, BindingResult bindingResult,
            @RequestParam(required = false) Integer idRol, RedirectAttributes redirect) {
        String titulo = "todoOk", mensaje = "ruta.reinicio";
        if (bindingResult.hasErrors()) {
            titulo = "error";
            mensaje = "ruta.error04";
        } else {
            try {
                rutaService.save(ruta, idRol);
            } catch (IllegalArgumentException e) {
                titulo = "error";
                mensaje = "ruta.error05";
            } catch (DataIntegrityViolationException e) {
                titulo = "error";
                mensaje = "ruta.error06";
            }
        }
        redirect.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/ruta/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idRuta, RedirectAttributes redirect) {
        String titulo = "todoOk", mensaje = "ruta.reinicio";
        try {
            rutaService.delete(idRuta);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "ruta.error01";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "ruta.error03";
        }
        redirect.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/ruta/listado";
    }
}

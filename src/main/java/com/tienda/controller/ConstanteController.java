package com.tienda.controller;

import com.tienda.domain.Constante;
import com.tienda.service.ConstanteService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/constante")
public class ConstanteController {

    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var constantes = constanteService.getConstantes();
        model.addAttribute("constantes", constantes);
        model.addAttribute("totalConstantes", constantes.size());
        return "constante/listado";
    }

    //Sirve para agregar (sin id) o modificar (con id) una constante
    @PostMapping("/guardar")
    public String guardar(@Valid Constante constante, BindingResult bindingResult, RedirectAttributes redirect) {
        String titulo = "todoOk", mensaje = "mensaje.actualizado";
        if (bindingResult.hasErrors()) {
            titulo = "error";
            mensaje = "constante.error04";
        } else {
            try {
                constanteService.save(constante);
            } catch (DataIntegrityViolationException e) {
                titulo = "error";
                mensaje = "constante.error05";
            }
        }
        redirect.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/constante/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idConstante, RedirectAttributes redirect) {
        String titulo = "todoOk", mensaje = "mensaje.eliminado";
        try {
            constanteService.delete(idConstante);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "constante.error01";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "constante.error03";
        }
        redirect.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/constante/listado";
    }
}

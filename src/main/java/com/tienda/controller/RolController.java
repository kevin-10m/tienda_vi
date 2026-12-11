package com.tienda.controller;

import com.tienda.domain.Rol;
import com.tienda.service.RolService;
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
@RequestMapping("/role")
public class RolController {

    private final RolService rolService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var roles = rolService.getRoles();
        model.addAttribute("roles", roles);
        model.addAttribute("totalRoles", roles.size());
        return "role/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("rolForm") @Valid Rol rol, BindingResult bindingResult, RedirectAttributes redirect) {
        String titulo = "todoOk", mensaje = "mensaje.actualizado";
        if (bindingResult.hasErrors()) {
            titulo = "error";
            mensaje = "rol.error04";
        } else {
            try {
                rolService.save(rol);
            } catch (DataIntegrityViolationException e) {
                titulo = "error";
                mensaje = "rol.error05";
            }
        }
        redirect.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/role/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idRol, RedirectAttributes redirect) {
        String titulo = "todoOk", mensaje = "mensaje.eliminado";
        try {
            rolService.delete(idRol);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "rol.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "rol.error02";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "rol.error03";
        }
        redirect.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/role/listado";
    }
}

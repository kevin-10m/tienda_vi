package com.tienda.controller;

import com.tienda.domain.Rol;
import com.tienda.service.RolService;
import com.tienda.service.UsuarioService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//Asignación de roles a los usuarios (tabla usuario_rol)
@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario_rol")
public class UsuarioRolController {

    private final UsuarioService usuarioService;
    private final RolService rolService;
    private final MessageSource messageSource;

    @GetMapping("/mantenimiento")
    public String mantenimiento(@RequestParam(required = false) Integer idUsuario, Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        if (idUsuario == null && !usuarios.isEmpty()) {
            idUsuario = usuarios.get(0).getIdUsuario();
        }
        if (idUsuario != null) {
            usuarioService.getUsuario(idUsuario).ifPresent(u -> {
                var asignados = u.getRoles().stream().map(Rol::getIdRol).toList();
                model.addAttribute("usuarioSel", u);
                model.addAttribute("rolesAsignados", u.getRoles());
                model.addAttribute("rolesDisponibles", rolService.getRoles().stream()
                        .filter(r -> !asignados.contains(r.getIdRol())).toList());
            });
        }
        return "usuario_rol/mantenimiento";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idUsuario, @RequestParam Integer idRol, RedirectAttributes redirect) {
        try {
            usuarioService.agregarRol(idUsuario, idRol);
            redirect.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", messageSource.getMessage("rol.error01", null, Locale.getDefault()));
        }
        return "redirect:/usuario_rol/mantenimiento?idUsuario=" + idUsuario;
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam Integer idUsuario, @RequestParam Integer idRol, RedirectAttributes redirect) {
        try {
            usuarioService.quitarRol(idUsuario, idRol);
            redirect.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", messageSource.getMessage("rol.error01", null, Locale.getDefault()));
        }
        return "redirect:/usuario_rol/mantenimiento?idUsuario=" + idUsuario;
    }
}

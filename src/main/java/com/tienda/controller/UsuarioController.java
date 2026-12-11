package com.tienda.controller;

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

@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        return "usuario/listado";
    }

    @PostMapping("/estado")
    public String cambiarEstado(@RequestParam Integer idUsuario, RedirectAttributes redirect) {
        String titulo = "todoOk", mensaje = "mensaje.actualizado";
        try {
            usuarioService.cambiarEstado(idUsuario);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "usuario.error01";
        }
        redirect.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/usuario/listado";
    }
}

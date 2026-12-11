package com.tienda.controller;

import com.tienda.domain.Usuario;
import com.tienda.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    //Solo se aceptan estos campos del formulario (evita que se envíen roles o el estado)
    @InitBinder("usuario")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields("username", "password", "nombre", "apellidos", "correo", "telefono");
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        if (!model.containsAttribute("usuario")) {
            model.addAttribute("usuario", new Usuario());
        }
        return "registro/nuevo";
    }

    @PostMapping("/crear")
    public String crear(@Valid Usuario usuario, BindingResult bindingResult,
            RedirectAttributes redirect) {
        String password = usuario.getPassword();
        if (bindingResult.hasErrors() || password == null || password.length() < 4) {
            redirect.addFlashAttribute("error", mensaje("usuario.error04"));
            usuario.setPassword(null);
            redirect.addFlashAttribute("usuario", usuario);
            return "redirect:/registro/nuevo";
        }
        try {
            usuarioService.registrar(usuario);
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", String.format(mensaje("registro.mensaje.usuario.o.correo"),
                    usuario.getUsername(), usuario.getCorreo()));
            usuario.setPassword(null);
            redirect.addFlashAttribute("usuario", usuario);
            return "redirect:/registro/nuevo";
        }
        redirect.addFlashAttribute("todoOk", mensaje("registro.ok"));
        return "redirect:/login";
    }

    private String mensaje(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }
}

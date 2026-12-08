
package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.service.UsuarioService;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String perfil(Principal principal, Model model) {

        Usuario usuario = usuarioService
                .buscarPorCorreo(principal.getName());

        if (usuario == null ||
                !Boolean.TRUE.equals(usuario.getActivo())) {

            return "redirect:/login";
        }

        model.addAttribute("usuario", usuario);

        return "perfil";
    }

    @PostMapping("/actualizar")
    public String actualizar(
            @RequestParam String nombre,
            @RequestParam(defaultValue = "") String telefono,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.actualizarPerfil(
                    principal.getName(),
                    nombre,
                    telefono);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Tu perfil fue actualizado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/perfil";
    }
}

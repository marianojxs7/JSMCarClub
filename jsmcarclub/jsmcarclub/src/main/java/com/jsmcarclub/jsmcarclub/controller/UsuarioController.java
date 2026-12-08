package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.service.UsuarioService;
import com.jsmcarclub.jsmcarclub.service.RolService;
import com.jsmcarclub.jsmcarclub.service.MensajeService;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final RolService rolService;
    private final MensajeService mensajeService;

    public UsuarioController(
            UsuarioService usuarioService,
            RolService rolService,
            MensajeService mensajeService) {

        this.usuarioService = usuarioService;
        this.rolService = rolService;
        this.mensajeService = mensajeService;
    }

    @GetMapping
    public String listar(
            Model model,
            Principal principal) {

        model.addAttribute("usuarios",
                usuarioService.listar());

        model.addAttribute("correoActual",
                principal.getName());

        return "admin/usuarios/listado";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioService.buscarPorId(id);

        if (usuario == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener("error.selectedUserNotFound"));

            return "redirect:/admin/usuarios";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolService.listar());

        model.addAttribute("cuentaPropia",
                usuario.getCorreo().equals(principal.getName()));

        return "admin/usuarios/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam Long id,
            @RequestParam String nombre,
            @RequestParam(defaultValue = "") String telefono,
            @RequestParam Long rolId,
            @RequestParam boolean activo,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.actualizarUsuarioAdministrativo(
                    id,
                    nombre,
                    telefono,
                    rolId,
                    activo,
                    principal.getName());

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener("success.userUpdated"));

            return "redirect:/admin/usuarios";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

            return "redirect:/admin/usuarios/editar/" + id;
        }
    }
}

package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.service.UsuarioService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(
            @RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam String contrasena,
            @RequestParam String confirmarContrasena,
            @RequestParam(defaultValue = "") String telefono,
            Model model) {

        model.addAttribute("nombre", nombre);
        model.addAttribute("correo", correo);
        model.addAttribute("telefono", telefono);

        if (!contrasena.equals(confirmarContrasena)) {

            model.addAttribute("error",
                    "Las contraseñas no coinciden.");

            return "registro";
        }

        try {

            usuarioService.registrarCliente(
                    nombre,
                    correo,
                    contrasena,
                    telefono);

            return "redirect:/login?registroExitoso";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "registro";

        } catch (DataIntegrityViolationException e) {

            model.addAttribute("error",
                    "No fue posible registrar la cuenta. "
                    + "Verifique que el correo no esté registrado.");

            return "registro";
        }
    }
}

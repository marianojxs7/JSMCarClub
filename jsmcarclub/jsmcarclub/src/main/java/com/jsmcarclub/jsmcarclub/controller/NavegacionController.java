
package com.jsmcarclub.jsmcarclub.controller;

import java.security.Principal;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavegacionController {

    @ModelAttribute("usuarioAutenticado")
    public boolean usuarioAutenticado(Principal principal) {
        return principal != null;
    }

    @ModelAttribute("administradorAutenticado")
    public boolean administradorAutenticado(
            Principal principal) {

        if (principal instanceof Authentication authentication) {

            return authentication.getAuthorities()
                    .stream()
                    .anyMatch(autoridad ->
                            autoridad.getAuthority()
                                    .equals("ROLE_ADMINISTRADOR"));
        }

        return false;
    }
}

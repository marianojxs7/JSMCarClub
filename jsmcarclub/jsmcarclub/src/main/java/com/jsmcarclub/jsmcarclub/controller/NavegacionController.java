
package com.jsmcarclub.jsmcarclub.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavegacionController {

    @ModelAttribute("usuarioAutenticado")
    public boolean usuarioAutenticado(Principal principal) {
        return principal != null;
    }
}

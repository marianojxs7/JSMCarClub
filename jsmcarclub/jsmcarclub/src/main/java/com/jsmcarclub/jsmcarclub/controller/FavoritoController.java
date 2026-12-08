package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Favorito;
import com.jsmcarclub.jsmcarclub.domain.Fotografia;
import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.service.FavoritoService;
import com.jsmcarclub.jsmcarclub.service.FotografiaService;
import com.jsmcarclub.jsmcarclub.service.UsuarioService;
import com.jsmcarclub.jsmcarclub.service.VehiculoService;
import com.jsmcarclub.jsmcarclub.service.MensajeService;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/favoritos")
public class FavoritoController {

    private final FavoritoService favoritoService;
    private final UsuarioService usuarioService;
    private final VehiculoService vehiculoService;
    private final FotografiaService fotografiaService;
    private final MensajeService mensajeService;

    public FavoritoController(
            FavoritoService favoritoService,
            UsuarioService usuarioService,
            VehiculoService vehiculoService,
            FotografiaService fotografiaService,
            MensajeService mensajeService) {

        this.favoritoService = favoritoService;
        this.usuarioService = usuarioService;
        this.vehiculoService = vehiculoService;
        this.fotografiaService = fotografiaService;
        this.mensajeService = mensajeService;
    }

    @GetMapping
    public String listar(Principal principal, Model model) {

        Usuario usuario = usuarioService
                .buscarPorCorreo(principal.getName());

        if (usuario == null ||
                !Boolean.TRUE.equals(usuario.getActivo())) {

            return "redirect:/login";
        }

        List<Favorito> favoritos =
                favoritoService.listarPorUsuario(usuario.getId());

        Map<Long, String> portadas = new HashMap<>();

        for (Favorito favorito : favoritos) {

            Vehiculo vehiculo = favorito.getVehiculo();

            if (Boolean.TRUE.equals(vehiculo.getActivo())) {

                List<Fotografia> fotos =
                        fotografiaService.listarPorVehiculo(
                                vehiculo.getId());

                if (!fotos.isEmpty()) {

                    portadas.put(
                            vehiculo.getId(),
                            fotos.get(0).getUrl());
                }
            }
        }

        model.addAttribute("favoritos", favoritos);
        model.addAttribute("portadas", portadas);

        return "favoritos";
    }

    @PostMapping("/agregar/{id}")
    public String agregar(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioService
                .buscarPorCorreo(principal.getName());

        if (usuario == null ||
                !Boolean.TRUE.equals(usuario.getActivo())) {

            return "redirect:/login";
        }

        Vehiculo vehiculo = vehiculoService.buscarPorId(id);

        if (vehiculo == null ||
                !Boolean.TRUE.equals(vehiculo.getActivo())) {

            return "redirect:/catalogo";
        }

        try {

            favoritoService.agregarFavorito(usuario, vehiculo);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    mensajeService.obtener("success.favoriteAdded"));

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener("error.favoriteAdd"));
        }

        return "redirect:/vehiculo/" + id;
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            @RequestParam(defaultValue = "favoritos") String origen,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioService
                .buscarPorCorreo(principal.getName());

        if (usuario == null ||
                !Boolean.TRUE.equals(usuario.getActivo())) {

            return "redirect:/login";
        }

        favoritoService.eliminar(usuario.getId(), id);

        redirectAttributes.addFlashAttribute(
                "exito",
                mensajeService.obtener("success.favoriteRemoved"));

        if ("detalle".equals(origen)) {

            return "redirect:/vehiculo/" + id;
        }

        return "redirect:/favoritos";
    }
}
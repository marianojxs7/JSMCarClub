package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.TipoVehiculo;
import com.jsmcarclub.jsmcarclub.service.TipoVehiculoService;
import com.jsmcarclub.jsmcarclub.service.MensajeService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tipos")
public class TipoVehiculoController {

    private final TipoVehiculoService tipoVehiculoService;
    private final MensajeService mensajeService;

    public TipoVehiculoController(
            TipoVehiculoService tipoVehiculoService,
            MensajeService mensajeService) {

        this.tipoVehiculoService = tipoVehiculoService;
        this.mensajeService = mensajeService;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("tipos",
                tipoVehiculoService.listar());

        return "admin/tipos/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("tipo", new TipoVehiculo());

        return "admin/tipos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(required = false) Long id,
            @RequestParam String nombre,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            tipoVehiculoService.guardarValidado(id, nombre);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener("success.typeSaved"));

            return "redirect:/admin/tipos";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    mensajeService.obtener("error.typeSave"));
        }

        TipoVehiculo tipo = new TipoVehiculo();

        tipo.setId(id);
        tipo.setNombre(nombre);

        model.addAttribute("tipo", tipo);

        return "admin/tipos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        TipoVehiculo tipo =
                tipoVehiculoService.buscarPorId(id);

        if (tipo == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener("error.typeNotFound"));

            return "redirect:/admin/tipos";
        }

        model.addAttribute("tipo", tipo);

        return "admin/tipos/formulario";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            tipoVehiculoService.eliminarValidado(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener("success.typeDeleted"));

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener("error.typeInUse"));
        }

        return "redirect:/admin/tipos";
    }
}
package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Marca;
import com.jsmcarclub.jsmcarclub.service.MarcaService;
import com.jsmcarclub.jsmcarclub.service.MensajeService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/marcas")
public class MarcaController {

    private final MarcaService marcaService;
    private final MensajeService mensajeService;

    public MarcaController(
            MarcaService marcaService,
            MensajeService mensajeService) {

        this.marcaService = marcaService;
        this.mensajeService = mensajeService;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("marcas", marcaService.listar());

        return "admin/marcas/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("marca", new Marca());

        return "admin/marcas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(required = false) Long id,
            @RequestParam String nombre,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            marcaService.guardarValidada(id, nombre);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener("success.brandSaved"));

            return "redirect:/admin/marcas";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    mensajeService.obtener("error.brandSave"));
        }

        Marca marca = new Marca();

        marca.setId(id);
        marca.setNombre(nombre);

        model.addAttribute("marca", marca);

        return "admin/marcas/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Marca marca = marcaService.buscarPorId(id);

        if (marca == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener("error.brandNotFound"));

            return "redirect:/admin/marcas";
        }

        model.addAttribute("marca", marca);

        return "admin/marcas/formulario";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            marcaService.eliminarValidada(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener("success.brandDeleted"));

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener("error.brandInUse"));
        }

        return "redirect:/admin/marcas";
    }
}